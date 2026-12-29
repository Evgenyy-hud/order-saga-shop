package com.example.service;



import com.example.models.Order;
import com.example.repo.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
//Работа с БД
@Service
public class OrderStore {

    private final OrderRepository repository;

    public OrderStore(OrderRepository repository) {
        this.repository = repository;
    }
    //создаем новую запись заказа
    public Order create(String productId, int quantity, int amountRub) {
        String id = UUID.randomUUID().toString();
        return repository.save(new Order(id, productId, quantity, amountRub));
    }

    public void save(Order order) {
        repository.save(order);
    }
    //Возвращаем по id
    public Order get(String id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден: " + id));
    }
    //Возвращаем все записи
    public List<Order> all() {
        return repository.findAll();
    }
}