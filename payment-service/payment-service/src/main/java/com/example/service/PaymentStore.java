package com.example.service;
import com.example.dto.ChargeRequest;
import com.example.repo.PaymentRepository;
import com.example.models.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentStore {

    private static final Logger log = LoggerFactory.getLogger(PaymentStore.class);

    private final PaymentRepository repository;

    public PaymentStore(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Payment charge(ChargeRequest request) {
        if (request.orderId() == null || request.orderId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нужен orderId");
        }
        if (request.amountRub() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Сумма должна быть больше нуля");
        }
        if ("fail-pay".equals(request.productId())) {
            log.info("Оплата заказа {} отклонена: товар fail-pay", request.orderId());
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Оплата отклонена для товара fail-pay");
        }

        Optional<Payment> existing = repository.findByOrderId(request.orderId());
        if (existing.isPresent()) {
            log.info("По заказу {} оплата уже есть, повторно не списываем", request.orderId());
            return existing.get();
        }

        Payment payment = repository.save(new Payment(
                UUID.randomUUID().toString(),
                request.orderId(),
                request.productId(),
                request.amountRub(),
                "CHARGED"));
        log.info("Списано {} руб. по заказу {}, платёж {}",
                payment.getAmountRub(), payment.getOrderId(), payment.getId());
        return payment;
    }

    @Transactional
    public Payment refund(String id) {
        Payment payment = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Платёж не найден: " + id));

        if ("REFUNDED".equals(payment.getStatus())) {
            log.info("Платёж {} уже возвращён", id);
            return payment;
        }

        payment.markRefunded();
        log.info("Возврат платежа {} по заказу {}", id, payment.getOrderId());
        return repository.save(payment);
    }

    public List<Payment> all() {
        return repository.findAll();
    }
}