package com.ecommerce.auth.presentation.advice;

import com.ecommerce.auth.domain.exception.InvalidCredentialsException;
import com.ecommerce.auth.domain.exception.UserAccountNotFoundException;
import com.ecommerce.auth.domain.exception.UserAlreadyExistsException;
import com.ecommerce.security.commons.servlet.BaseRestExceptionHandler;
import com.ecommerce.security.commons.web.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce las excepciones de dominio del servicio de autenticación a respuestas HTTP.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends BaseRestExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleUserAlreadyExists(UserAlreadyExistsException userAlreadyExistsException,
                                                                    HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.CONFLICT, userAlreadyExistsException.getMessage(), httpRequest);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(InvalidCredentialsException invalidCredentialsException,
                                                                     HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, invalidCredentialsException.getMessage(), httpRequest);
    }

    @ExceptionHandler(UserAccountNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUserAccountNotFound(UserAccountNotFoundException userAccountNotFoundException,
                                                                      HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, userAccountNotFoundException.getMessage(), httpRequest);
    }
}
