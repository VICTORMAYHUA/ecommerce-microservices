package com.ecommerce.order.domain.exception;

/**
 * No fue posible comunicarse con el servicio de productos.
 */
public class ProductCatalogCommunicationException extends RuntimeException {

    public ProductCatalogCommunicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
