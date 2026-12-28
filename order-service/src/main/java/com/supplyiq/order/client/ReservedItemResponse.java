package com.supplyiq.order.client;

import java.math.BigDecimal;

public record ReservedItemResponse(
    String sku,
    int quantity,
    BigDecimal unitPrice
){
}
