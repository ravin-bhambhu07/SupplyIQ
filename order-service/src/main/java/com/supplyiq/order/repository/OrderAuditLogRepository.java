package com.supplyiq.order.repository;

import com.supplyiq.order.entity.OrderAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderAuditLogRepository extends JpaRepository<OrderAuditLog, Long> {
}