package com.example.controllers;

import com.example.dto.ChargeRequest;
import com.example.models.Payment;
import com.example.service.PaymentStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentStore store;

    public PaymentController(PaymentStore store) {
        this.store = store;
    }

    @GetMapping
    public List<Payment> all() {
        return store.all();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment charge(@RequestBody ChargeRequest request) {
        return store.charge(request);
    }

    @PostMapping("/{id}/refund")
    public Payment refund(@PathVariable String id) {
        return store.refund(id);
    }
}
