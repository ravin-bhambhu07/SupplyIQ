package com.supplyiq.inventory.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateInventoryItemRequest(
        @NotBlank @Size(max = 50) String sku,
        @NotBlank String name,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal unitPrice,
        @NotNull @PositiveOrZero Integer availableQuantity
) {
}
