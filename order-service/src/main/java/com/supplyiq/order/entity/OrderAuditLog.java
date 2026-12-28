package com.supplyiq.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_audit_logs")
public class OrderAuditLog extends BaseEntity {

    @Column(nullable = false)
    private Long orderId;          // kis order pe hua

    @Column(nullable = false)
    private String action;         // kya try kiya, jaise "STATUS_CHANGE_REJECTED"

    private String message;        // kyun fail hua (exception ka message)

    // JPA ke liye khaali constructor (protected = bahar se koi use na kare)
    protected OrderAuditLog() {
    }

    // hum is constructor se row banayenge
    public OrderAuditLog(Long orderId, String action, String message) {
        this.orderId = orderId;
        this.action = action;
        this.message = message;
    }
}