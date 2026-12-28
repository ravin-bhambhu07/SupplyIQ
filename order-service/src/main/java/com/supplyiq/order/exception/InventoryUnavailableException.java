package com.supplyiq.order.exception;


// ye tb call hogi fallback method se jb inventory service available na ho
// 1. RetryableException - bnd pdi hai
// 2. FeigenDerverException - 5xx wali errors
// 3. CallNotPermittedException - circuit open hai
public class InventoryUnavailableException extends RuntimeException {
    public InventoryUnavailableException(String message,
        Throwable cause
    ){
        super(message,cause);
    }
}
