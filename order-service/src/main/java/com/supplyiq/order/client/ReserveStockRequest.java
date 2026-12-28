package com.supplyiq.order.client;

import java.util.List;

public record ReserveStockRequest(
    Long orderId,
    List<ReserveItemRequest> items
) {
    
}
