package com.supplyiq.order.client;

public record ReserveItemRequest(
    String sku,
    int quantity
) {
    
}
