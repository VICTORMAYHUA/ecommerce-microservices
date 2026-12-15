package com.ecommerce.order.application.service.implementation;

import com.ecommerce.order.application.dto.request.AuthenticatedRequester;
import com.ecommerce.order.application.dto.request.CreatePurchaseOrderRequest;
import com.ecommerce.order.application.dto.request.PurchaseOrderItemRequest;
import com.ecommerce.order.application.dto.response.PurchaseOrderResponse;
import com.ecommerce.order.application.mapper.PurchaseOrderMapper;
import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.application.port.ProductSnapshot;
import com.ecommerce.order.application.service.PurchaseOrderService;
import com.ecommerce.order.domain.exception.ProductUnavailableException;
import com.ecommerce.order.domain.exception.PurchaseOrderNotFoundException;
import com.ecommerce.order.domain.model.PurchaseOrder;
import com.ecommerce.order.domain.model.PurchaseOrderItem;
import com.ecommerce.order.infrastructure.persistence.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImplementation implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductCatalogPort productCatalogPort;
    private final PurchaseOrderMapper purchaseOrderMapper;

    @Override
    @Transactional
    public PurchaseOrderResponse createPurchaseOrder(CreatePurchaseOrderRequest createPurchaseOrderRequest,
                                                     AuthenticatedRequester authenticatedRequester) {
        Map<Long, Integer> requestedQuantityByProduct = groupQuantitiesByProduct(createPurchaseOrderRequest.items());

        Map<Long, ProductSnapshot> verifiedProducts = verifyAvailability(requestedQuantityByProduct);

        PurchaseOrder newPurchaseOrder = new PurchaseOrder(authenticatedRequester.username());
        requestedQuantityByProduct.forEach((productIdentifier, requestedQuantity) -> {
            ProductSnapshot verifiedProduct = verifiedProducts.get(productIdentifier);
            productCatalogPort.decreaseStock(productIdentifier, requestedQuantity);
            newPurchaseOrder.addItem(new PurchaseOrderItem(
                    productIdentifier, verifiedProduct.name(), verifiedProduct.unitPrice(), requestedQuantity));
        });

        return purchaseOrderMapper.toPurchaseOrderResponse(purchaseOrderRepository.save(newPurchaseOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> findPurchaseOrdersOfRequester(AuthenticatedRequester authenticatedRequester) {
        return purchaseOrderRepository.findAllByCustomerUsernameOrderByCreatedAtDesc(authenticatedRequester.username())
                .stream()
                .map(purchaseOrderMapper::toPurchaseOrderResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOrderResponse findPurchaseOrderById(Long purchaseOrderIdentifier,
                                                       AuthenticatedRequester authenticatedRequester) {
        PurchaseOrder existingPurchaseOrder = purchaseOrderRepository.findById(purchaseOrderIdentifier)
                .filter(purchaseOrder -> authenticatedRequester.administrator()
                        || purchaseOrder.belongsTo(authenticatedRequester.username()))
                .orElseThrow(() -> new PurchaseOrderNotFoundException(purchaseOrderIdentifier));
        return purchaseOrderMapper.toPurchaseOrderResponse(existingPurchaseOrder);
    }

    /**
     * Si el cliente envía el mismo producto dos veces, se suman las cantidades en una sola línea.
     */
    private Map<Long, Integer> groupQuantitiesByProduct(List<PurchaseOrderItemRequest> itemRequests) {
        Map<Long, Integer> requestedQuantityByProduct = new LinkedHashMap<>();
        itemRequests.forEach(itemRequest -> requestedQuantityByProduct.merge(
                itemRequest.productIdentifier(), itemRequest.quantity(), Integer::sum));
        return requestedQuantityByProduct;
    }

    /**
     * Verifica todos los productos antes de descontar stock, para no dejar descuentos a medias
     * cuando un producto de la lista no está disponible.
     */
    private Map<Long, ProductSnapshot> verifyAvailability(Map<Long, Integer> requestedQuantityByProduct) {
        Map<Long, ProductSnapshot> verifiedProducts = new LinkedHashMap<>();
        requestedQuantityByProduct.forEach((productIdentifier, requestedQuantity) -> {
            ProductSnapshot productSnapshot = productCatalogPort.findProduct(productIdentifier);
            if (!productSnapshot.canFulfill(requestedQuantity)) {
                throw new ProductUnavailableException("El producto '" + productSnapshot.name()
                        + "' no tiene stock suficiente (disponible: " + productSnapshot.stockQuantity() + ")");
            }
            verifiedProducts.put(productIdentifier, productSnapshot);
        });
        return verifiedProducts;
    }
}
