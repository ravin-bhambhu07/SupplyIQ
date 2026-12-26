package com.supplyiq.order.dto;

import com.supplyiq.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

// ye data hum bna rhe hn bahar se nhi aa rha 
// isliye koi validation nhi hai
public record OrderResponse(
        Long id,
        Long customerId,
        OrderStatus status,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemResponse> items
) {
}