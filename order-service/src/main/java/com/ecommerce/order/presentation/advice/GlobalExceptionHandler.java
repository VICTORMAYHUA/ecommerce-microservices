package com.ecommerce.order.presentation.advice;

import com.ecommerce.order.domain.exception.ProductCatalogCommunicationException;
import com.ecommerce.order.domain.exception.ProductUnavailableException;
import com.ecommerce.order.domain.exception.PurchaseOrderNotFoundException;
import com.ecommerce.security.commons.servlet.BaseRestExceptionHandler;
import com.ecommerce.security.commons.web.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends BaseRestExceptionHandler {

    @ExceptionHandler(PurchaseOrderNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handlePurchaseOrderNotFound(PurchaseOrderNotFoundException purchaseOrderNotFoundException,
                                                                        HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, purchaseOrderNotFoundException.getMessage(), httpRequest);
    }

    @ExceptionHandler(ProductUnavailableException.class)
    public ResponseEntity<ApiErrorResponse> handleProductUnavailable(ProductUnavailableException productUnavailableException,
                                                                     HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.CONFLICT, productUnavailableException.getMessage(), httpRequest);
    }

    @ExceptionHandler(ProductCatalogCommunicationException.class)
    public ResponseEntity<ApiErrorResponse> handleProductCatalogCommunication(
            ProductCatalogCommunicationException communicationException, HttpServletRequest httpRequest) {
        log.error("Fallo de comunicación con product-service", communicationException);
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, communicationException.getMessage(), httpRequest);
    }
}
