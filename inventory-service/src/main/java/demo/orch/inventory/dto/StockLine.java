package demo.orch.inventory.dto;
//для возврата наличие товара
public record StockLine(String productId, int available) {
}
