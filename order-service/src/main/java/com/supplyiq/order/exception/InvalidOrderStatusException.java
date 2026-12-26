package com.supplyiq.order.exception;

import com.supplyiq.order.entity.OrderStatus;

public class InvalidOrderStatusException extends RuntimeException {
    
    public InvalidOrderStatusException(OrderStatus current,OrderStatus next){
        super("Cannot change order status from "+current+" to "+next);
    }
}
