package com.supplyiq.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

// One row per (order, sku) that inventory has reserved.
// The unique constraint is the idempotency guard: the same order can never reserve the same SKU twice,
// even if two identical requests race past the service-level check.
@Entity
@Table(name = "stock_reservations",
        uniqueConstraints = @UniqueConstraint(name = "uk_reservation_order_sku", columnNames = {"order_id", "sku"}))
public class StockReservation extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(nullable = false, length = 50)
    private String sku;

    @Column(nullable = false)
    private int quantity;

    // Price at reservation time; order-service uses this instead of trusting the client's price.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    protected StockReservation() {
    }

    public StockReservation(Long orderId, String sku, int quantity, BigDecimal unitPrice) {
        this.orderId = orderId;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = ReservationStatus.RESERVED;
    }

    public void markReleased() {
        this.status = ReservationStatus.RELEASED;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
