package com.example;

/**
 * Копия контракта оплаты. Общего jar с payment-service нет:
 * дирижёр описывает JSON, который сам же и отправляет.
 */
public record ChargeRequest(String orderId, String productId, int amountRub) {
}
