package com.supplyiq.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="inventory-service", url="${clients.inventory.url}")
public interface InventoryClient {
    

    @PostMapping("/api/v1/inventory/reservations")
    ReservationResponse reserve(@RequestBody ReserveStockRequest request);

    @PostMapping("/api/v1/inventory/reservations/{orderId}/release")
    ReservationResponse release(@PathVariable("orderId") Long orderId);
}
