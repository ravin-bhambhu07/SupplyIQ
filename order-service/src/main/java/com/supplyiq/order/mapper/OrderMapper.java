package com.supplyiq.order.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.supplyiq.order.dto.OrderItemResponse;
import com.supplyiq.order.dto.OrderResponse;
import com.supplyiq.order.entity.Order;
import com.supplyiq.order.entity.OrderItem;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items);
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getProductSku(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice());
    }
}
