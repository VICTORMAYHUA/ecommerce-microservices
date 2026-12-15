package com.ecommerce.product.presentation.controller;

import com.ecommerce.product.application.dto.request.CreateProductRequest;
import com.ecommerce.product.application.dto.request.DecreaseStockRequest;
import com.ecommerce.product.application.dto.request.UpdateProductRequest;
import com.ecommerce.product.application.dto.response.PageResponse;
import com.ecommerce.product.application.dto.response.ProductResponse;
import com.ecommerce.product.application.service.ProductCommandService;
import com.ecommerce.product.application.service.ProductQueryService;
import com.ecommerce.product.application.service.ProductStockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductQueryService productQueryService;
    private final ProductCommandService productCommandService;
    private final ProductStockService productStockService;

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> findActiveProducts(
            @RequestParam(name = "name", required = false) String nameFragment,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(productQueryService.findActiveProducts(nameFragment, pageable));
    }

    @GetMapping("/{productIdentifier}")
    public ResponseEntity<ProductResponse> findProductById(@PathVariable Long productIdentifier) {
        return ResponseEntity.ok(productQueryService.findActiveProductById(productIdentifier));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest createProductRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productCommandService.createProduct(createProductRequest));
    }

    @PutMapping("/{productIdentifier}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long productIdentifier,
                                                         @Valid @RequestBody UpdateProductRequest updateProductRequest) {
        return ResponseEntity.ok(productCommandService.updateProduct(productIdentifier, updateProductRequest));
    }

    @DeleteMapping("/{productIdentifier}")
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long productIdentifier) {
        productCommandService.deactivateProduct(productIdentifier);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{productIdentifier}/stock/decrease")
    public ResponseEntity<ProductResponse> decreaseStock(@PathVariable Long productIdentifier,
                                                         @Valid @RequestBody DecreaseStockRequest decreaseStockRequest) {
        return ResponseEntity.ok(productStockService.decreaseStock(productIdentifier, decreaseStockRequest));
    }
}
