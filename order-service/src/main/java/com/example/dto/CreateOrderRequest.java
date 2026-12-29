package com.example.dto;
// входящие данные клиента
public record CreateOrderRequest(String productId, int quantity) {
}
