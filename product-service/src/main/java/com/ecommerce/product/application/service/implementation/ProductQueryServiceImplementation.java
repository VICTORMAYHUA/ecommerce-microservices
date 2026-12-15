package com.ecommerce.product.application.service.implementation;

import com.ecommerce.product.application.dto.response.PageResponse;
import com.ecommerce.product.application.dto.response.ProductResponse;
import com.ecommerce.product.application.mapper.ProductMapper;
import com.ecommerce.product.application.service.ProductQueryService;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductQueryServiceImplementation implements ProductQueryService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse findActiveProductById(Long productIdentifier) {
        return productRepository.findByIdAndActiveTrue(productIdentifier)
                .map(productMapper::toProductResponse)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));
    }

    @Override
    public PageResponse<ProductResponse> findActiveProducts(String nameFragment, Pageable pageable) {
        Page<Product> productPage = (nameFragment == null || nameFragment.isBlank())
                ? productRepository.findAllByActiveTrue(pageable)
                : productRepository.findAllByActiveTrueAndNameContainingIgnoreCase(nameFragment.trim(), pageable);
        return PageResponse.fromPage(productPage, productMapper::toProductResponse);
    }
}
