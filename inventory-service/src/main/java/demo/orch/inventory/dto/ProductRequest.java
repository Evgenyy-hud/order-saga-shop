package demo.orch.inventory.dto;
//нужен для передачи новых данных при обновлении уже существующего товара на складе
public record ProductRequest(String name, int priceRub, int available) {
}