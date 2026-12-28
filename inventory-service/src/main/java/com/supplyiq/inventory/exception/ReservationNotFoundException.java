package com.supplyiq.inventory.exception;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(Long orderId) {
        super("No stock reservation for order: " + orderId);
    }
}
