package com.supplyiq.inventory.dto;

import com.supplyiq.inventory.entity.ReservationStatus;

import java.util.List;

public record ReservationResponse(
        Long orderId,
        ReservationStatus status,
        List<ReservedItemResponse> items
) {
}
