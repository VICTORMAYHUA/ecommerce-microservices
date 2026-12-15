package com.ecommerce.product.application.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long productIdentifier,
        String name,
        String description,
        BigDecimal unitPrice,
        Integer stockQuantity,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
