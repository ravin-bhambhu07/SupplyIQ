package com.supplyiq.order.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.supplyiq.order.dto.CreateOrderRequest;
import com.supplyiq.order.dto.OrderMetricsResponse;
import com.supplyiq.order.dto.OrderResponse;
import com.supplyiq.order.dto.PageResponse;
import com.supplyiq.order.dto.UpdateOrderStatusRequest;
import com.supplyiq.order.service.OrderMetrics;
import com.supplyiq.order.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMetrics orderMetrics;

    public OrderController(OrderService orderService, OrderMetrics orderMetrics) {
        this.orderService = orderService;
        this.orderMetrics = orderMetrics;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            // @Valid ke bina dto ke checks nhi chlege
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(
            @PathVariable Long id) {
        return orderService.getOrder(id);
    }

    // put means pura resource replace krna
    // patch means sirf ek hissa change krna
    @PatchMapping("/{id}/status")
    public OrderResponse updateOrderStatus(@PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateOrderStatus(id, request.status());
    }

    // get all orders
    @GetMapping
    public PageResponse<OrderResponse> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orderService.getOrders(page, size);
    }

    @GetMapping("/metrics")
    public OrderMetricsResponse getMetrics() {
        return orderMetrics.snapshot();
    }

}
