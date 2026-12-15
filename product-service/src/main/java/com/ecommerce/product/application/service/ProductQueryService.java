package com.ecommerce.product.application.service;

import com.ecommerce.product.application.dto.response.PageResponse;
import com.ecommerce.product.application.dto.response.ProductResponse;
import org.springframework.data.domain.Pageable;

/**
 * Operaciones de solo lectura del catálogo (segregación de interfaces: lectura separada de escritura).
 */
public interface ProductQueryService {

    ProductResponse findActiveProductById(Long productIdentifier);

    PageResponse<ProductResponse> findActiveProducts(String nameFragment, Pageable pageable);
}
