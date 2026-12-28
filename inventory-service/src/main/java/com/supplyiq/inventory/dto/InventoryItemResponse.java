package com.supplyiq.inventory.dto;

import java.math.BigDecimal;

public record InventoryItemResponse(
        String sku,
        String name,
        BigDecimal unitPrice,
        int availableQuantity,
        int reservedQuantity
) {
}
