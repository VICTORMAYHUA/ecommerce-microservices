package com.ecommerce.product.application.service.implementation;

import com.ecommerce.product.application.dto.request.DecreaseStockRequest;
import com.ecommerce.product.application.dto.response.ProductResponse;
import com.ecommerce.product.application.mapper.ProductMapper;
import com.ecommerce.product.application.service.ProductStockService;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductStockServiceImplementation implements ProductStockService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse decreaseStock(Long productIdentifier, DecreaseStockRequest decreaseStockRequest) {
        Product existingProduct = productRepository.findByIdAndActiveTrue(productIdentifier)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));
        existingProduct.decreaseStock(decreaseStockRequest.quantity());
        return productMapper.toProductResponse(productRepository.save(existingProduct));
    }
}
