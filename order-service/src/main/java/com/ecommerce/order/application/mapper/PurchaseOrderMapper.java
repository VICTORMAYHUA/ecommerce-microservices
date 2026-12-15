package com.ecommerce.order.application.mapper;

import com.ecommerce.order.application.dto.response.PurchaseOrderItemResponse;
import com.ecommerce.order.application.dto.response.PurchaseOrderResponse;
import com.ecommerce.order.domain.model.PurchaseOrder;
import com.ecommerce.order.domain.model.PurchaseOrderItem;
import org.springframework.stereotype.Component;

@Component
public class PurchaseOrderMapper {

    public PurchaseOrderResponse toPurchaseOrderResponse(PurchaseOrder purchaseOrder) {
        return new PurchaseOrderResponse(
                purchaseOrder.getId(),
                purchaseOrder.getCustomerUsername(),
                purchaseOrder.getStatus().name(),
                purchaseOrder.getTotalAmount(),
                purchaseOrder.getCreatedAt(),
                purchaseOrder.getItems().stream()
                        .map(this::toPurchaseOrderItemResponse)
                        .toList()
        );
    }

    private PurchaseOrderItemResponse toPurchaseOrderItemResponse(PurchaseOrderItem purchaseOrderItem) {
        return new PurchaseOrderItemResponse(
                purchaseOrderItem.getProductIdentifier(),
                purchaseOrderItem.getProductName(),
                purchaseOrderItem.getUnitPrice(),
                purchaseOrderItem.getQuantity(),
                purchaseOrderItem.getSubtotal()
        );
    }
}
