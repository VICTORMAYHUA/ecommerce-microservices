package com.ecommerce.order.presentation.controller;

import com.ecommerce.order.application.dto.request.AuthenticatedRequester;
import com.ecommerce.order.application.dto.request.CreatePurchaseOrderRequest;
import com.ecommerce.order.application.dto.response.PurchaseOrderResponse;
import com.ecommerce.order.application.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private static final String ADMINISTRATOR_AUTHORITY = "ROLE_ADMIN";

    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    public ResponseEntity<PurchaseOrderResponse> createPurchaseOrder(
            @Valid @RequestBody CreatePurchaseOrderRequest createPurchaseOrderRequest,
            Authentication authentication) {
        PurchaseOrderResponse createdPurchaseOrder = purchaseOrderService.createPurchaseOrder(
                createPurchaseOrderRequest, toAuthenticatedRequester(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPurchaseOrder);
    }

    @GetMapping("/mine")
    public ResponseEntity<List<PurchaseOrderResponse>> findMyPurchaseOrders(Authentication authentication) {
        return ResponseEntity.ok(purchaseOrderService.findPurchaseOrdersOfRequester(toAuthenticatedRequester(authentication)));
    }

    @GetMapping("/{purchaseOrderIdentifier}")
    public ResponseEntity<PurchaseOrderResponse> findPurchaseOrderById(@PathVariable Long purchaseOrderIdentifier,
                                                                       Authentication authentication) {
        return ResponseEntity.ok(purchaseOrderService.findPurchaseOrderById(
                purchaseOrderIdentifier, toAuthenticatedRequester(authentication)));
    }

    private AuthenticatedRequester toAuthenticatedRequester(Authentication authentication) {
        boolean administrator = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ADMINISTRATOR_AUTHORITY::equals);
        return new AuthenticatedRequester(authentication.getName(), administrator);
    }
}
