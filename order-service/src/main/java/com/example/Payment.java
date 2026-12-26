package com.example;


public record Payment(String id, String orderId, String productId, int amountRub, String status) {
}
