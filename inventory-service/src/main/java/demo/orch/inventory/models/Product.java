package demo.orch.inventory.models;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private String id;
    private String name;
    private int priceRub;
    private int available;   // сколько штук осталось


    protected Product() {
    }

    // создаём новый товар
    public Product(String id) {
        this.id = id;
    }

    // задаём название, цену и остаток
    public void update(String name, int priceRub, int available) {
        this.name = name;
        this.priceRub = priceRub;
        this.available = available;
    }


    public void take(int quantity) {
        this.available -= quantity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getPriceRub() { return priceRub; }
    public int getAvailable() { return available; }
}