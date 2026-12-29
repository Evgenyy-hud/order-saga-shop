package demo.orch.inventory.controllers;

import demo.orch.inventory.models.Product;
import demo.orch.inventory.dto.CreateProductRequest;
import demo.orch.inventory.dto.ProductRequest;
import demo.orch.inventory.repo.ProductRepository;
import demo.orch.inventory.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.DeleteMapping;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository products;
    private final InventoryService store;

    public ProductController(ProductRepository products, InventoryService store) {
        this.products = products;
        this.store = store;
    }


    @GetMapping
    public List<Product> all() {
        return products.findAll();
    }

    @GetMapping("/{id}")
    public Product one(@PathVariable String id) {
        return products.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден: " + id));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody CreateProductRequest request) {
        return store.createProduct(request);
    }
    @PutMapping("/{id}")
    public Product save(@PathVariable String id, @RequestBody ProductRequest request) {
        return store.saveProduct(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        store.deleteProduct(id);
    }

}