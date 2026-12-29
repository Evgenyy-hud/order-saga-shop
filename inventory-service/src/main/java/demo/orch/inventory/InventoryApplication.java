package demo.orch.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Сервис склада. Умеет зарезервировать товар и показать остатки.
 * Про деньги не знает. Если товара мало, отвечает отказом — компенсацию
 * запускает не он, а дирижёр в сервисе заказов.
 */
@SpringBootApplication
public class InventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }
}
