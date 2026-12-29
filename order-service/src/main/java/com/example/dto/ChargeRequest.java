package com.example.dto;

//отправляется по сети в сервис оплаты
public record ChargeRequest(String orderId, String productId, int amountRub) {
}
