package com.example.client;

import com.example.dto.ChargeRequest;
import com.example.dto.Payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

//отправляем данные в сервис списания
@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(RestClient.Builder builder, @Value("${payment.url}") String paymentUrl) {
        this.restClient = builder.baseUrl(paymentUrl).build();
    }
//списание денег
    public Payment charge(String orderId, String productId, int amountRub) {
        return restClient.post()
                .uri("/api/payments")
                .body(new ChargeRequest(orderId, productId, amountRub))
                .retrieve()
                .body(Payment.class);
    }
//оплата не прошла
    public Payment refund(String paymentId) {
        return restClient.post()
                .uri("/api/payments/{id}/refund", paymentId)
                .retrieve()
                .body(Payment.class);
    }
}
