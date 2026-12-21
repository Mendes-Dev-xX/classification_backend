package com.mendesdev.stockcoffe.dtos;

import java.time.Instant;

public record MovementResponse(
        Long id,
        Long productId,
        String productName,
        String type,
        int quantity,
        String personName,
        Instant createdAt
) {
}
