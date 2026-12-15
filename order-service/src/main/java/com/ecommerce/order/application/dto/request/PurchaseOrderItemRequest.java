package com.ecommerce.order.application.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PurchaseOrderItemRequest(

        @NotNull(message = "El identificador del producto es obligatorio")
        @Positive(message = "El identificador del producto debe ser positivo")
        Long productIdentifier,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que cero")
        @Max(value = 1000, message = "La cantidad máxima por producto es 1000")
        Integer quantity
) {
}
