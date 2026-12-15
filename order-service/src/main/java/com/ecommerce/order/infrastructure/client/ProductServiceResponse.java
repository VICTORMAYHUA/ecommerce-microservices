package com.ecommerce.order.infrastructure.client;

import java.math.BigDecimal;

/**
 * Formato JSON que devuelve product-service. Solo se mapean los campos necesarios.
 */
public record ProductServiceResponse(
        Long productIdentifier,
        String name,
        BigDecimal unitPrice,
        Integer stockQuantity,
        boolean active
) {
}
