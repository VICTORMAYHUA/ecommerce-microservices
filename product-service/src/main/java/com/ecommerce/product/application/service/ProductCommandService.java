package com.ecommerce.product.application.service;

import com.ecommerce.product.application.dto.request.CreateProductRequest;
import com.ecommerce.product.application.dto.request.UpdateProductRequest;
import com.ecommerce.product.application.dto.response.ProductResponse;

/**
 * Operaciones que modifican el catálogo (solo administradores).
 */
public interface ProductCommandService {

    ProductResponse createProduct(CreateProductRequest createProductRequest);

    ProductResponse updateProduct(Long productIdentifier, UpdateProductRequest updateProductRequest);

    void deactivateProduct(Long productIdentifier);
}
