package com.example.controller;

import com.example.dto.CreateOrderRequest;
import com.example.models.Order;
import com.example.service.OrderSaga;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
// Сюда изночально попадает сам заказ из шлюза
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderSaga saga;

    public OrderController(OrderSaga saga) {
        this.saga = saga;
    }

    @GetMapping
    public List<Order> all() {
        return saga.all();
    }

    @GetMapping("/{id}")
    public Order one(@PathVariable String id) {
        return saga.get(id);
    }

    /**
     * Ответ приходит уже с конечным статусом: дирижёр дожидается оплаты и склада
    */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order place(@RequestBody CreateOrderRequest request) {
        return saga.place(request);
    }
}
