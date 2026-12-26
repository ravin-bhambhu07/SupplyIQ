package com.supplyiq.order.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

public record OrderItemRequest(
    @NotBlank
    String productSku,
    // dto mn always Wrapper use kro taki agla null bheje to
    //  hum aage entity mn @Notnull se use pkd paye
    @NotNull
    @Positive
    Integer quantity,

    @NotNull
    @Positive
    BigDecimal unitPrice
) {
    
}
