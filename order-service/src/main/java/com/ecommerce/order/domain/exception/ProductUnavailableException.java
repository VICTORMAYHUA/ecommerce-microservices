package com.ecommerce.order.domain.exception;

/**
 * El producto no existe, está inactivo o no tiene stock suficiente.
 */
public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(String message) {
        super(message);
    }
}
