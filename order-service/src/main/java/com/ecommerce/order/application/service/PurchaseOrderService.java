package com.ecommerce.order.application.service;

import com.ecommerce.order.application.dto.request.AuthenticatedRequester;
import com.ecommerce.order.application.dto.request.CreatePurchaseOrderRequest;
import com.ecommerce.order.application.dto.response.PurchaseOrderResponse;

import java.util.List;

public interface PurchaseOrderService {

    PurchaseOrderResponse createPurchaseOrder(CreatePurchaseOrderRequest createPurchaseOrderRequest,
                                              AuthenticatedRequester authenticatedRequester);

    List<PurchaseOrderResponse> findPurchaseOrdersOfRequester(AuthenticatedRequester authenticatedRequester);

    PurchaseOrderResponse findPurchaseOrderById(Long purchaseOrderIdentifier, AuthenticatedRequester authenticatedRequester);
}
