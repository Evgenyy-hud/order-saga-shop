package com.example.models;


import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders") // order — зарезервированное слово в SQL
public class Order {

    @Id
    private String id;
    private String productId;
    private int quantity;
    private int amountRub;
    private String status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_history", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "step_no")
    @Column(name = "note", columnDefinition = "text")
    private List<String> history = new ArrayList<>();

    protected Order() { } // нужен Hibernate

    public Order(String id, String productId, int quantity, int amountRub) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.amountRub = amountRub;
        this.status = "NEW";
    }

    public void addStep(String newStatus, String note) {
        this.status = newStatus;
        this.history.add(note);
    }

    public String getId() { return id; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public int getAmountRub() { return amountRub; }
    public String getStatus() { return status; }
    public List<String> getHistory() { return List.copyOf(history); }
}