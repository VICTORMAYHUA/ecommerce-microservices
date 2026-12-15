package com.ecommerce.order.infrastructure.client;

import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.application.port.ProductSnapshot;
import com.ecommerce.order.domain.exception.ProductCatalogCommunicationException;
import com.ecommerce.order.domain.exception.ProductUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Adaptador que implementa el puerto {@link ProductCatalogPort} usando Feign y traduce
 * los errores HTTP a excepciones del dominio.
 */
@Component
@RequiredArgsConstructor
public class ProductCatalogFeignAdapter implements ProductCatalogPort {

    private static final int CONFLICT_STATUS_CODE = 409;

    private final ProductServiceFeignClient productServiceFeignClient;

    @Override
    public ProductSnapshot findProduct(Long productIdentifier) {
        try {
            ProductServiceResponse productServiceResponse = productServiceFeignClient.findProductById(productIdentifier);
            return new ProductSnapshot(
                    productServiceResponse.productIdentifier(),
                    productServiceResponse.name(),
                    productServiceResponse.unitPrice(),
                    productServiceResponse.stockQuantity(),
                    productServiceResponse.active());
        } catch (FeignException.NotFound productNotFoundException) {
            throw new ProductUnavailableException("El producto " + productIdentifier + " no existe o no está activo");
        } catch (FeignException productServiceException) {
            throw new ProductCatalogCommunicationException("No se pudo consultar el servicio de productos", productServiceException);
        }
    }

    @Override
    public void decreaseStock(Long productIdentifier, int quantityToDecrease) {
        try {
            productServiceFeignClient.decreaseStock(productIdentifier, new DecreaseStockServiceRequest(quantityToDecrease));
        } catch (FeignException.NotFound productNotFoundException) {
            throw new ProductUnavailableException("El producto " + productIdentifier + " no existe o no está activo");
        } catch (FeignException productServiceException) {
            if (productServiceException.status() == CONFLICT_STATUS_CODE) {
                throw new ProductUnavailableException("El producto " + productIdentifier + " ya no tiene stock suficiente");
            }
            throw new ProductCatalogCommunicationException("No se pudo actualizar el stock del producto", productServiceException);
        }
    }
}
