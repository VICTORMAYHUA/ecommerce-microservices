package com.ecommerce.product.application.service.implementation;

import com.ecommerce.product.application.dto.request.CreateProductRequest;
import com.ecommerce.product.application.dto.request.UpdateProductRequest;
import com.ecommerce.product.application.dto.response.ProductResponse;
import com.ecommerce.product.application.mapper.ProductMapper;
import com.ecommerce.product.application.service.ProductCommandService;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductCommandServiceImplementation implements ProductCommandService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse createProduct(CreateProductRequest createProductRequest) {
        Product newProduct = productMapper.toNewProduct(createProductRequest);
        return productMapper.toProductResponse(productRepository.save(newProduct));
    }

    @Override
    public ProductResponse updateProduct(Long productIdentifier, UpdateProductRequest updateProductRequest) {
        Product existingProduct = findActiveProductOrThrow(productIdentifier);
        existingProduct.updateDetails(
                updateProductRequest.name().trim(),
                updateProductRequest.description(),
                updateProductRequest.unitPrice(),
                updateProductRequest.stockQuantity());
        return productMapper.toProductResponse(productRepository.save(existingProduct));
    }

    @Override
    public void deactivateProduct(Long productIdentifier) {
        Product existingProduct = findActiveProductOrThrow(productIdentifier);
        existingProduct.deactivate();
        productRepository.save(existingProduct);
    }

    private Product findActiveProductOrThrow(Long productIdentifier) {
        return productRepository.findByIdAndActiveTrue(productIdentifier)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));
    }
}
