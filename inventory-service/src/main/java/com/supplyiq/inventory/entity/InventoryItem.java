package com.supplyiq.inventory.entity;

import com.supplyiq.inventory.exception.InsufficientStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

// One row per product variant (SKU).
// available = can still be sold, reserved = held for orders that are not finished yet.
@Entity
@Table(name = "inventory_items")
public class InventoryItem extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int availableQuantity;

    @Column(nullable = false)
    private int reservedQuantity;

    protected InventoryItem() {
    }

    public InventoryItem(String sku, String name, BigDecimal unitPrice, int availableQuantity) {
        this.sku = sku;
        this.name = name;
        this.unitPrice = unitPrice;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
    }

    // available -> reserved. Caller must hold a row lock (see InventoryItemRepository.findAllBySkuForUpdate).
    public void reserve(int quantity) {
        if (availableQuantity < quantity) {
            throw new InsufficientStockException(sku, quantity, availableQuantity);
        }
        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    // reserved -> available (order cancelled / failed).
    public void release(int quantity) {
        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }
}
