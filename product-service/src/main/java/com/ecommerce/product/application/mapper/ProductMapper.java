package com.ecommerce.product.application.mapper;

import com.ecommerce.product.application.dto.request.CreateProductRequest;
import com.ecommerce.product.application.dto.response.ProductResponse;
import com.ecommerce.product.domain.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toNewProduct(CreateProductRequest createProductRequest) {
        return Product.builder()
                .name(createProductRequest.name().trim())
                .description(createProductRequest.description())
                .unitPrice(createProductRequest.unitPrice())
                .stockQuantity(createProductRequest.stockQuantity())
                .build();
    }

    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getUnitPrice(),
                product.getStockQuantity(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
