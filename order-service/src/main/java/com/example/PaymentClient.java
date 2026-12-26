package com.example;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Вызовы сервиса оплаты. Здесь нет решения «что делать дальше» —
 * только отправить запрос и вернуть ответ. Решает OrderSaga.
 */
@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(RestClient.Builder builder, @Value("${payment.url}") String paymentUrl) {
        this.restClient = builder.baseUrl(paymentUrl).build();
    }

    public Payment charge(String orderId, String productId, int amountRub) {
        return restClient.post()
                .uri("/api/payments")
                .body(new ChargeRequest(orderId, productId, amountRub))
                .retrieve()
                .body(Payment.class);
    }

    public Payment refund(String paymentId) {
        return restClient.post()
                .uri("/api/payments/{id}/refund", paymentId)
                .retrieve()
                .body(Payment.class);
    }
}
