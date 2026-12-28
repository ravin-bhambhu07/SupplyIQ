package com.supplyiq.inventory.dto;

import java.math.BigDecimal;

// unitPrice = inventory's price at reservation time (the trusted price).
public record ReservedItemResponse(
        String sku,
        int quantity,
        BigDecimal unitPrice
) {
}
