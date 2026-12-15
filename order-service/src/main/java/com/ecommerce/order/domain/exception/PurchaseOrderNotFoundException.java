package com.ecommerce.order.domain.exception;

public class PurchaseOrderNotFoundException extends RuntimeException {

    public PurchaseOrderNotFoundException(Long purchaseOrderIdentifier) {
        super("No existe la orden con el identificador: " + purchaseOrderIdentifier);
    }
}
