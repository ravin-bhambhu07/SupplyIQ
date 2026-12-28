package com.supplyiq.order.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.supplyiq.order.entity.OrderAuditLog;
import com.supplyiq.order.repository.OrderAuditLogRepository;

@Service
public class OrderAuditLogService {
    
    private final OrderAuditLogRepository logRepository;

    public OrderAuditLogService(OrderAuditLogRepository logRepository){
        this.logRepository=logRepository;
    }


    // ab ye always apni saparate transaction mein chla krega 
    // agr ise kisi transactional method ne call kiya to bhi
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(Long orderId, String action, String message){
        logRepository.save(new OrderAuditLog(orderId,action,message));
    }
}
