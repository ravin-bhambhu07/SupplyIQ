package com.supplyiq.order.exception;

// ye hmne specific order ke ek case ke liye exception class bnayi hai
// jo exact issue target kregi through unchecked exception
// Runtime isliye use kiya taki unchecked rhe because
// Transactional by default ispe rollback kr dega
// agr service ise use kre to controller and sbko ise use krna pdta checked mein to
public class OrderNotFoundException extends RuntimeException{
    public OrderNotFoundException(Long id){
        // ye apni parent class RuntimeException ko de dega ye msg ab
        // usme e.getMessage() se ye message nikal skte hn
        super("Order not found: "+id);
    }
}
