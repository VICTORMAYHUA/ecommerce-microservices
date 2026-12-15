package com.ecommerce.product.domain.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long productIdentifier) {
        super("No existe un producto activo con el identificador: " + productIdentifier);
    }
}
