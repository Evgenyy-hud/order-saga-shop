package demo.orch.inventory.dto;
//принимает заказ который приходит из order-service
public record ReserveRequest(String orderId, String productId, int quantity) {
}
