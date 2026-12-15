package com.ecommerce.product.presentation.advice;

import com.ecommerce.product.domain.exception.InsufficientStockException;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.security.commons.servlet.BaseRestExceptionHandler;
import com.ecommerce.security.commons.web.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends BaseRestExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleProductNotFound(ProductNotFoundException productNotFoundException,
                                                                  HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, productNotFoundException.getMessage(), httpRequest);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiErrorResponse> handleInsufficientStock(InsufficientStockException insufficientStockException,
                                                                    HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.CONFLICT, insufficientStockException.getMessage(), httpRequest);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleConcurrentModification(
            ObjectOptimisticLockingFailureException concurrentModificationException, HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.CONFLICT,
                "El producto fue modificado por otra operación, intente nuevamente", httpRequest);
    }
}
