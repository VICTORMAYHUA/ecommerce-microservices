package com.ecommerce.order.application.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PurchaseOrderResponse(
        Long purchaseOrderIdentifier,
        String customerUsername,
        String status,
        BigDecimal totalAmount,
        Instant createdAt,
        List<PurchaseOrderItemResponse> items
) {
}
