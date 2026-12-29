package com.example.dto;

//Принимает квитанцию от сервиса оплаты
public record Payment(String id, String orderId, String productId, int amountRub, String status) {
}
