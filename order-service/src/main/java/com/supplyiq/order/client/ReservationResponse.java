package com.supplyiq.order.client;

import java.util.List;

public record ReservationResponse(
    Long orderId,
    String status,
    List<ReservedItemResponse> items){
}
