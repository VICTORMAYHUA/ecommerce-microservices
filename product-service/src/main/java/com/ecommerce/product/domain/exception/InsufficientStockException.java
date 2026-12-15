package com.ecommerce.product.domain.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(Long productIdentifier, int availableQuantity, int requestedQuantity) {
        super("Stock insuficiente para el producto " + productIdentifier
                + ": disponible " + availableQuantity + ", solicitado " + requestedQuantity);
    }
}
