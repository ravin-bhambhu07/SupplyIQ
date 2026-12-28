package com.supplyiq.order.dto;

import java.time.Instant;
import java.util.Map;

import com.supplyiq.order.entity.OrderStatus;

public record OrderMetricsResponse(
    // jbse service start hui hai total kitne orders bne
    long ordersCreated,
    // every status kitni baar set hua hai jaise
    // PLACED=50 times
    Map<OrderStatus, Long> statusChange,
    Instant lastOrderAt
) {
    
}
