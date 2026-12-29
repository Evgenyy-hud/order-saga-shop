package demo.orch.inventory.controllers;

import demo.orch.inventory.models.Reservation;
import demo.orch.inventory.dto.ReserveRequest;
import demo.orch.inventory.dto.StockLine;
import demo.orch.inventory.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class InventoryController {

    private final InventoryService store;

    public InventoryController(InventoryService store) {
        this.store = store;
    }

    @GetMapping("/api/stock")
    public List<StockLine> stock() {
        return store.stock();
    }

    @GetMapping("/api/reservations")
    public List<Reservation> reservations() {
        return store.reservations();
    }

    @PostMapping("/api/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation reserve(@RequestBody ReserveRequest request) {
        return store.reserve(request);
    }
}
