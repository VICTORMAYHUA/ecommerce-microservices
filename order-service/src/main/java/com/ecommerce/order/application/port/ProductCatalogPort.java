package com.ecommerce.order.application.port;

/**
 * Puerto de salida hacia el catálogo de productos. La capa de aplicación no sabe si detrás
 * hay Feign, REST, mensajería o un doble de prueba (inversión de dependencias).
 */
public interface ProductCatalogPort {

    ProductSnapshot findProduct(Long productIdentifier);

    void decreaseStock(Long productIdentifier, int quantityToDecrease);
}
