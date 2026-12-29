package com.example.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    private String id;

    @Column(nullable = false, unique = true) // один заказ — один платёж
    private String orderId;

    private String productId;
    private int amountRub;
    private String status;

    protected Payment() { // нужен Hibernate
    }

    public Payment(String id, String orderId, String productId, int amountRub, String status) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.amountRub = amountRub;
        this.status = status;
    }

    public void markRefunded() {
        this.status = "REFUNDED";
    }

    public String getId() { return id; }
    public String getOrderId() { return orderId; }
    public String getProductId() { return productId; }
    public int getAmountRub() { return amountRub; }
    public String getStatus() { return status; }
}