package com.example.service;


import com.example.client.InventoryClient;
import com.example.client.PaymentClient;
import com.example.dto.CreateOrderRequest;
import com.example.dto.Payment;
import com.example.dto.ProductInfo;
import com.example.models.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

// дирижёр саги
@Service
public class OrderSaga {

    private static final Logger log = LoggerFactory.getLogger(OrderSaga.class);


    private final OrderStore orders;
    private final PaymentClient payment;
    private final InventoryClient inventory;

    public OrderSaga(OrderStore orders, PaymentClient payment, InventoryClient inventory) {
        this.orders = orders;
        this.payment = payment;
        this.inventory = inventory;
    }

    public Order place(CreateOrderRequest request) {
        if (request.productId() == null || request.productId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нужен productId");
        }
        if (request.quantity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество должно быть больше нуля");
        }

        ProductInfo product = findProduct(request.productId());
        int amount = request.quantity() * product.priceRub();
        Order order = orders.create(request.productId(), request.quantity(), amount);
        step(order, "NEW", "Заказ создан. Сумма " + amount + " руб.");
        log.info("Сага {}: старт, товар {}, {} шт.", order.getId(), request.productId(), request.quantity());

        Payment charged;
        try {
            charged = payment.charge(order.getId(), request.productId(), amount);
        } catch (RestClientResponseException ex) {
            // Деньги не списаны, компенсировать нечего. Заказ просто отменяем.
            step(order, "CANCELLED", "Оплата отказала: " + shortError(ex));
            log.info("Сага {}: оплата отказала", order.getId());
            return order;
        } catch (RestClientException ex) {
            step(order, "CANCELLED", "Сервис оплаты недоступен: " + ex.getMessage());
            log.info("Сага {}: оплата недоступна", order.getId());
            return order;
        }
        step(order, "PAID", "Деньги списаны, платёж " + charged.id());

        try {
            inventory.reserve(order.getId(), request.productId(), request.quantity());
        } catch (RestClientException ex) {
            String why = ex instanceof RestClientResponseException response
                    ? shortError(response)
                    : ex.getMessage();
            step(order, "PAID", "Склад отказал: " + why);
            log.info("Сага {}: склад отказал, запускаю возврат {}", order.getId(), charged.id());
            compensate(order, charged.id());
            return order;
        }

        step(order, "CONFIRMED", "Товар зарезервирован. Заказ подтверждён.");
        log.info("Сага {}: подтверждена", order.getId());
        return order;
    }


    private void compensate(Order order, String paymentId) {
        try {
            payment.refund(paymentId);
            step(order, "CANCELLED", "Деньги возвращены, платёж " + paymentId);
        } catch (RestClientException ex) {
            step(order, "COMPENSATION_FAILED",
                    "Товар не выдан, а вернуть деньги не удалось: " + ex.getMessage());
        }
    }

    private void step(Order order, String status, String note) {
        order.addStep(status, note);
        orders.save(order);
    }
    private ProductInfo findProduct(String productId) {
        try {
            return inventory.getProduct(productId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден: " + productId);
        } catch (RestClientException ex) {
            log.warn("Не удалось узнать цену товара {}: {}", productId, ex.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Склад недоступен, попробуйте позже");
        }
    }

    private static String shortError(RestClientResponseException ex) {
        String body = ex.getResponseBodyAsString();
        String marker = "\"message\":\"";
        int start = body == null ? -1 : body.indexOf(marker);
        if (start >= 0) {
            int from = start + marker.length();
            int end = body.indexOf('"', from);
            if (end > from) {
                return body.substring(from, end);
            }
        }
        return "код " + ex.getStatusCode().value();
    }

    public Order get(String id) {
        return orders.get(id);
    }

    public List<Order> all() {
        return orders.all();
    }
}
