package com.example;
// для создание резерва товара
public record ReserveRequest(String orderId, String productId, int quantity) {
}
