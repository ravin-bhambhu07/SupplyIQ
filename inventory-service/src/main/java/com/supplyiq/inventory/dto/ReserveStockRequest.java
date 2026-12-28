package com.supplyiq.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

// Sent by order-service: "hold these quantities for this order".
public record ReserveStockRequest(
        @NotNull @Positive Long orderId,
        @NotEmpty @Valid List<ReserveItemRequest> items
) {
}
