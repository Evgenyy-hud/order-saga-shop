package com.example.client;

import com.example.dto.ProductInfo;
import com.example.dto.ReserveRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
//отправляем данные на склад
@Component
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(RestClient.Builder builder, @Value("${inventory.url}") String inventoryUrl) {
        this.restClient = builder.baseUrl(inventoryUrl).build();
    }
//Резервируем товар
    public void reserve(String orderId, String productId, int quantity) {
        restClient.post()
                .uri("/api/reservations")
                .body(new ReserveRequest(orderId, productId, quantity))
                .retrieve()
                .toBodilessEntity();
    }
    public ProductInfo getProduct(String productId) {
        return restClient.get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .body(ProductInfo.class);
    }
}
