package com.supplyiq.inventory.controller;

import com.supplyiq.inventory.dto.CreateInventoryItemRequest;
import com.supplyiq.inventory.dto.InventoryItemResponse;
import com.supplyiq.inventory.dto.ReservationResponse;
import com.supplyiq.inventory.dto.ReserveStockRequest;
import com.supplyiq.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryItemResponse> getAllItems() {
        return inventoryService.getAllItems();
    }

    @GetMapping("/{sku}")
    public InventoryItemResponse getItem(@PathVariable String sku) {
        return inventoryService.getItem(sku);
    }

    @PostMapping
    public ResponseEntity<InventoryItemResponse> createItem(@Valid @RequestBody CreateInventoryItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createItem(request));
    }

    // Called by order-service (Feign) when an order is placed.
    @PostMapping("/reservations")
    public ReservationResponse reserve(@Valid @RequestBody ReserveStockRequest request) {
        return inventoryService.reserve(request);
    }

    @GetMapping("/reservations/{orderId}")
    public ReservationResponse getReservation(@PathVariable Long orderId) {
        return inventoryService.getReservation(orderId);
    }

    // Called by order-service when an order is cancelled.
    @PostMapping("/reservations/{orderId}/release")
    public ReservationResponse release(@PathVariable Long orderId) {
        return inventoryService.release(orderId);
    }
}
