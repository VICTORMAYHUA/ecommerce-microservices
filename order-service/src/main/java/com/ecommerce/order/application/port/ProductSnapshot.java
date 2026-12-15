package com.ecommerce.order.application.port;

import java.math.BigDecimal;

/**
 * Datos del producto que necesita order-service, independientes del formato del servicio remoto.
 */
public record ProductSnapshot(
        Long productIdentifier,
        String name,
        BigDecimal unitPrice,
        Integer stockQuantity,
        boolean active
) {

    public boolean canFulfill(int requestedQuantity) {
        return active && stockQuantity >= requestedQuantity;
    }
}
