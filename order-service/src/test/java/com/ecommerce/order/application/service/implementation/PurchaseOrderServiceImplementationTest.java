package com.ecommerce.order.application.service.implementation;

import com.ecommerce.order.application.dto.request.AuthenticatedRequester;
import com.ecommerce.order.application.dto.request.CreatePurchaseOrderRequest;
import com.ecommerce.order.application.dto.request.PurchaseOrderItemRequest;
import com.ecommerce.order.application.dto.response.PurchaseOrderResponse;
import com.ecommerce.order.application.mapper.PurchaseOrderMapper;
import com.ecommerce.order.application.port.ProductCatalogPort;
import com.ecommerce.order.application.port.ProductSnapshot;
import com.ecommerce.order.domain.exception.ProductUnavailableException;
import com.ecommerce.order.domain.exception.PurchaseOrderNotFoundException;
import com.ecommerce.order.domain.model.PurchaseOrder;
import com.ecommerce.order.infrastructure.persistence.PurchaseOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceImplementationTest {

    private static final AuthenticatedRequester CUSTOMER_REQUESTER = new AuthenticatedRequester("maria.lopez", false);

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private ProductCatalogPort productCatalogPort;

    private PurchaseOrderServiceImplementation purchaseOrderService;

    @BeforeEach
    void setUpPurchaseOrderService() {
        purchaseOrderService = new PurchaseOrderServiceImplementation(
                purchaseOrderRepository, productCatalogPort, new PurchaseOrderMapper());
    }

    @Test
    void shouldCreateOrderMergingRepeatedProductsAndCalculatingTotal() {
        when(productCatalogPort.findProduct(1L))
                .thenReturn(new ProductSnapshot(1L, "Mouse inalámbrico", new BigDecimal("50.00"), 10, true));
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenAnswer(saveInvocation -> saveInvocation.getArgument(0));

        CreatePurchaseOrderRequest createPurchaseOrderRequest = new CreatePurchaseOrderRequest(List.of(
                new PurchaseOrderItemRequest(1L, 2),
                new PurchaseOrderItemRequest(1L, 1)));

        PurchaseOrderResponse createdPurchaseOrder = purchaseOrderService.createPurchaseOrder(
                createPurchaseOrderRequest, CUSTOMER_REQUESTER);

        assertThat(createdPurchaseOrder.items()).hasSize(1);
        assertThat(createdPurchaseOrder.items().get(0).quantity()).isEqualTo(3);
        assertThat(createdPurchaseOrder.totalAmount()).isEqualByComparingTo("150.00");
        assertThat(createdPurchaseOrder.customerUsername()).isEqualTo("maria.lopez");
        verify(productCatalogPort).decreaseStock(1L, 3);
    }

    @Test
    void shouldNotDecreaseAnyStockWhenOneProductIsUnavailable() {
        when(productCatalogPort.findProduct(1L))
                .thenReturn(new ProductSnapshot(1L, "Mouse inalámbrico", new BigDecimal("50.00"), 10, true));
        when(productCatalogPort.findProduct(2L))
                .thenReturn(new ProductSnapshot(2L, "Monitor 27 pulgadas", new BigDecimal("900.00"), 0, true));

        CreatePurchaseOrderRequest createPurchaseOrderRequest = new CreatePurchaseOrderRequest(List.of(
                new PurchaseOrderItemRequest(1L, 1),
                new PurchaseOrderItemRequest(2L, 1)));

        assertThatThrownBy(() -> purchaseOrderService.createPurchaseOrder(createPurchaseOrderRequest, CUSTOMER_REQUESTER))
                .isInstanceOf(ProductUnavailableException.class);
        verify(productCatalogPort, never()).decreaseStock(anyLong(), anyInt());
        verify(purchaseOrderRepository, never()).save(any(PurchaseOrder.class));
    }

    @Test
    void shouldHideOrderThatBelongsToAnotherCustomer() {
        PurchaseOrder foreignPurchaseOrder = new PurchaseOrder("otro.cliente");
        when(purchaseOrderRepository.findById(5L)).thenReturn(Optional.of(foreignPurchaseOrder));

        assertThatThrownBy(() -> purchaseOrderService.findPurchaseOrderById(5L, CUSTOMER_REQUESTER))
                .isInstanceOf(PurchaseOrderNotFoundException.class);
    }

    @Test
    void shouldAllowAdministratorToSeeAnyOrder() {
        PurchaseOrder foreignPurchaseOrder = new PurchaseOrder("otro.cliente");
        when(purchaseOrderRepository.findById(5L)).thenReturn(Optional.of(foreignPurchaseOrder));

        PurchaseOrderResponse foundPurchaseOrder = purchaseOrderService.findPurchaseOrderById(
                5L, new AuthenticatedRequester("admin", true));

        assertThat(foundPurchaseOrder.customerUsername()).isEqualTo("otro.cliente");
    }
}
