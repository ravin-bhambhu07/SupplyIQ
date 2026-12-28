package com.supplyiq.inventory.dto;

import java.time.Instant;
import java.util.Map;

// Same error shape as order-service, so clients handle every service's errors the same way.
public record ErrorResponse(
        int status,
        String message,
        Map<String, String> errors,
        Instant timestamp
) {
}
