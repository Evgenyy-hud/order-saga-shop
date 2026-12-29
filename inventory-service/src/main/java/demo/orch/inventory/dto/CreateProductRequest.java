package demo.orch.inventory.dto;
//добавление нового товара на склад
public record CreateProductRequest(String id, String name, int priceRub, int available) {
}