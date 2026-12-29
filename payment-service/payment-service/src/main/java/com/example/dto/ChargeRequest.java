package com.example.dto;

public record ChargeRequest(String orderId, String productId, int amountRub) {
}
