package com.ecommerce.order.application.dto.response;

import java.math.BigDecimal;

public record PurchaseOrderItemResponse(
        Long productIdentifier,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {
}
