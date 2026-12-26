package com.example;

//ответ от платежного сервиса
public record Payment(String id, String orderId, String productId, int amountRub, String status) {
}
