package com.example.dto;
// отправляется на склад для бронирования товара
public record ReserveRequest(String orderId, String productId, int quantity) {
}
