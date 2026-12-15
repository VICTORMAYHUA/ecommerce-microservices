package com.ecommerce.product.application.service;

import com.ecommerce.product.application.dto.request.DecreaseStockRequest;
import com.ecommerce.product.application.dto.response.ProductResponse;

/**
 * Operaciones de inventario que consumen otros microservicios (por ejemplo, order-service).
 */
public interface ProductStockService {

    ProductResponse decreaseStock(Long productIdentifier, DecreaseStockRequest decreaseStockRequest);
}
