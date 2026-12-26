package com.example;
// входящие данные клиента
public record CreateOrderRequest(String productId, int quantity) {
}
