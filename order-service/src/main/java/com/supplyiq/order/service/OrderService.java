package com.supplyiq.order.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supplyiq.order.client.InventoryGateway;
import com.supplyiq.order.client.ReserveItemRequest;
import com.supplyiq.order.client.ReserveStockRequest;
import com.supplyiq.order.dto.CreateOrderRequest;
import com.supplyiq.order.dto.OrderItemRequest;
import com.supplyiq.order.dto.OrderResponse;
import com.supplyiq.order.dto.PageResponse;
import com.supplyiq.order.entity.Order;
import com.supplyiq.order.entity.OrderStatus;
import com.supplyiq.order.exception.InvalidOrderStatusException;
import com.supplyiq.order.exception.OrderNotFoundException;
import com.supplyiq.order.mapper.OrderMapper;
import com.supplyiq.order.repository.OrderRepository;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderAuditLogService logService;
    private final OrderMetrics metrics;
    private final InventoryGateway inventoryGateway;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper,
                        OrderAuditLogService logService, OrderMetrics metrics,
                        InventoryGateway inventoryGateway) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.logService = logService;
        this.metrics = metrics;
        this.inventoryGateway = inventoryGateway;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order(request.customerId());

        for (OrderItemRequest item : request.items()) {
            order.addItem(item.productSku(), item.quantity(), item.unitPrice());
        }

        Order savedOrder = orderRepository.saveAndFlush(order);

        List<ReserveItemRequest> items = request.items().stream()
                .map(item -> new ReserveItemRequest(item.productSku(), item.quantity()))
                .toList();

        // retry + circuit breaker + fallback ke saath inventory call
        inventoryGateway.reserve(new ReserveStockRequest(savedOrder.getId(), items));

        metrics.orderCreated();
        log.info("Order created id={} customerId={} total={}",
                savedOrder.getId(), savedOrder.getCustomerId(), savedOrder.getTotalAmount());

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatus nextStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        OrderStatus oldStatus = order.getStatus();
        try {
            order.changeStatus(nextStatus);
        } catch (InvalidOrderStatusException ex) {
            logService.recordFailure(id, "STATUS_CHANGE_REJECTED", ex.getMessage());
            throw ex;
        }

        // cancel → reserved stock wapas inventory ko
        if (nextStatus == OrderStatus.CANCELLED) {
            inventoryGateway.release(id);
        }

        metrics.statusChanged(nextStatus);
        log.info("Order status changed id={} {} -> {}", id, oldStatus, nextStatus);
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());

        Page<Order> orders = orderRepository.findAll(pageable);

        List<OrderResponse> content = orders.getContent().stream()
                .map(orderMapper::toResponse)
                .toList();

        return new PageResponse<>(content, orders.getNumber(), orders.getSize(),
                orders.getTotalElements(), orders.getTotalPages());
    }
}