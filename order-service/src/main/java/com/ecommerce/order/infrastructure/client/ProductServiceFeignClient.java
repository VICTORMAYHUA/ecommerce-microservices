package com.ecommerce.order.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Cliente HTTP declarativo hacia product-service, resuelto por nombre a través de Eureka.
 */
@FeignClient(name = "product-service", path = "/api/products")
public interface ProductServiceFeignClient {

    @GetMapping("/{productIdentifier}")
    ProductServiceResponse findProductById(@PathVariable("productIdentifier") Long productIdentifier);

    @PatchMapping("/{productIdentifier}/stock/decrease")
    ProductServiceResponse decreaseStock(@PathVariable("productIdentifier") Long productIdentifier,
                                         @RequestBody DecreaseStockServiceRequest decreaseStockServiceRequest);
}
