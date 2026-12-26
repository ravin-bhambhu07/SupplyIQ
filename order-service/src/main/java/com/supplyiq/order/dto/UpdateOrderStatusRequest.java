package com.supplyiq.order.dto;

import com.supplyiq.order.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(

    @NotNull
    OrderStatus status
) {
    
}
