package demo.orch.inventory.service;

import demo.orch.inventory.dto.*;
import demo.orch.inventory.models.*;
import demo.orch.inventory.repo.ProductRepository;
import demo.orch.inventory.repo.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final ProductRepository products;
    private final ReservationRepository reservations;

    public InventoryService(ProductRepository products, ReservationRepository reservations) {
        this.products = products;
        this.reservations = reservations;
    }

    @Transactional
    public Reservation reserve(ReserveRequest request) {
        if (request.quantity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество должно быть больше нуля");
        }

        // 1. Берём товар и блокируем его строку до конца транзакции
        Product product = products.findByIdForUpdate(request.productId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Товар не найден: " + request.productId()));

        // 2. Повторный запрос по тому же заказу: остаток второй раз не списываем
        Optional<Reservation> already = reservations.findById(request.orderId());
        if (already.isPresent()) {
            log.info("Резерв заказа {} уже есть", request.orderId());
            return already.get();
        }

        // 3. Хватает ли товара
        if (product.getAvailable() < request.quantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Не хватает товара " + product.getId() + ": есть " + product.getAvailable()
                            + ", нужно " + request.quantity());
        }

        // 4. Уменьшаем остаток и сохраняем резерв
        product.take(request.quantity());
        log.info("Резерв {} шт. {} для заказа {}. Осталось {}", request.quantity(),
                product.getId(), request.orderId(), product.getAvailable());
        return reservations.save(
                new Reservation(request.orderId(), request.productId(), request.quantity()));
    }
    @Transactional
    public Product saveProduct(String id, ProductRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нужно название товара");
        }
        if (request.priceRub() < 1 || request.available() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверная цена или остаток");
        }

        // есть такой товар: меняем его, нет: создаём новый
        Product product = products.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Товар не найден: " + id));
        product.update(request.name(), request.priceRub(), request.available());
        return products.save(product);
    }
    @Transactional
    public Product createProduct(CreateProductRequest request) {
        if (request.id() == null || request.id().isBlank()
                || request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нужны id и название товара");
        }
        if (request.priceRub() < 1 || request.available() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверная цена или остаток");
        }
        if (products.existsById(request.id())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Товар уже есть: " + request.id());
        }

        Product product = new Product(request.id());
        product.update(request.name(), request.priceRub(), request.available());
        return products.save(product);
    }
    @Transactional
    public void deleteProduct(String id) {
        Product product = products.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Товар не найден: " + id));
        products.delete(product);
        log.info("Товар {} удалён", id);
    }
    public List<StockLine> stock() {
        return products.findAll().stream()
                .map(p -> new StockLine(p.getId(), p.getAvailable()))
                .toList();
    }

    public List<Reservation> reservations() {
        return reservations.findAll();
    }
}