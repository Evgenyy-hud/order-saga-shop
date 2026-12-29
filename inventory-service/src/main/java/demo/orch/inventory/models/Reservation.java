package demo.orch.inventory.models;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
//бронирование заказа
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    private String orderId;   // один заказ = один резерв
    private String productId;
    private int quantity;

    protected Reservation() {
    }

    public Reservation(String orderId, String productId, int quantity) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public String getOrderId() { return orderId; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}