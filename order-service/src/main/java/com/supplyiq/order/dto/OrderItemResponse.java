package com.supplyiq.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String productSku,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {
}