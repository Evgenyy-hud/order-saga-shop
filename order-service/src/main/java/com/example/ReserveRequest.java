package com.example;

public record ReserveRequest(String orderId, String productId, int quantity) {
}
