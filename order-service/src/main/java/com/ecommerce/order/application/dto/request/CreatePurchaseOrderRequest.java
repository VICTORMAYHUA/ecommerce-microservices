package com.ecommerce.order.application.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePurchaseOrderRequest(

        @NotEmpty(message = "La orden debe tener al menos un producto")
        @Size(max = 50, message = "La orden admite como máximo 50 productos distintos")
        List<@Valid PurchaseOrderItemRequest> items
) {
}
