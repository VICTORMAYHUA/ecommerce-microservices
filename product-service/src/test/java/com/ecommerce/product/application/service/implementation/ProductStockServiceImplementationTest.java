package com.ecommerce.product.application.service.implementation;

import com.ecommerce.product.application.dto.request.DecreaseStockRequest;
import com.ecommerce.product.application.dto.response.ProductResponse;
import com.ecommerce.product.application.mapper.ProductMapper;
import com.ecommerce.product.domain.exception.InsufficientStockException;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import com.ecommerce.product.infrastructure.persistence.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductStockServiceImplementationTest {

    private static final Long EXISTING_PRODUCT_IDENTIFIER = 7L;

    @Mock
    private ProductRepository productRepository;

    private ProductStockServiceImplementation productStockService;

    @BeforeEach
    void setUpProductStockService() {
        productStockService = new ProductStockServiceImplementation(productRepository, new ProductMapper());
    }

    @Test
    void shouldDecreaseStockWhenQuantityIsAvailable() {
        Product existingProduct = buildProductWithStock(10);
        when(productRepository.findByIdAndActiveTrue(EXISTING_PRODUCT_IDENTIFIER)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(saveInvocation -> saveInvocation.getArgument(0));

        ProductResponse updatedProduct = productStockService.decreaseStock(EXISTING_PRODUCT_IDENTIFIER, new DecreaseStockRequest(3));

        assertThat(updatedProduct.stockQuantity()).isEqualTo(7);
    }

    @Test
    void shouldRejectDecreaseWhenStockIsInsufficient() {
        Product existingProduct = buildProductWithStock(2);
        when(productRepository.findByIdAndActiveTrue(EXISTING_PRODUCT_IDENTIFIER)).thenReturn(Optional.of(existingProduct));

        assertThatThrownBy(() -> productStockService.decreaseStock(EXISTING_PRODUCT_IDENTIFIER, new DecreaseStockRequest(5)))
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void shouldRejectDecreaseWhenProductDoesNotExist() {
        when(productRepository.findByIdAndActiveTrue(EXISTING_PRODUCT_IDENTIFIER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productStockService.decreaseStock(EXISTING_PRODUCT_IDENTIFIER, new DecreaseStockRequest(1)))
                .isInstanceOf(ProductNotFoundException.class);
    }

    private Product buildProductWithStock(int stockQuantity) {
        return Product.builder()
                .id(EXISTING_PRODUCT_IDENTIFIER)
                .name("Teclado mecánico")
                .description("Teclado con switches rojos")
                .unitPrice(new BigDecimal("199.90"))
                .stockQuantity(stockQuantity)
                .build();
    }
}
