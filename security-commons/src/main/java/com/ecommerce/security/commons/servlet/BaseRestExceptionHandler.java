package com.ecommerce.security.commons.servlet;

import com.ecommerce.security.commons.web.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Manejo de errores técnicos común a todos los microservicios.
 * Cada servicio la extiende con un {@code @RestControllerAdvice} y agrega solo sus excepciones de dominio
 * (principio abierto/cerrado: se extiende sin modificar esta clase).
 */
public abstract class BaseRestExceptionHandler {

    private static final Logger EXCEPTION_LOGGER = LoggerFactory.getLogger(BaseRestExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException validationException,
                                                                   HttpServletRequest httpRequest) {
        List<String> validationErrors = validationException.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .toList();
        ApiErrorResponse errorResponse = ApiErrorResponse.withValidationErrors(
                HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "La solicitud tiene datos inválidos", httpRequest.getRequestURI(), validationErrors);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(HttpMessageNotReadableException unreadableBodyException,
                                                                 HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es un JSON válido", httpRequest);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleArgumentTypeMismatch(MethodArgumentTypeMismatchException typeMismatchException,
                                                                       HttpServletRequest httpRequest) {
        String errorMessage = "El parámetro '" + typeMismatchException.getName() + "' tiene un valor inválido";
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errorMessage, httpRequest);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException accessDeniedException,
                                                               HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "No tiene permisos para realizar esta operación", httpRequest);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(NoResourceFoundException noResourceFoundException,
                                                                   HttpServletRequest httpRequest) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "La ruta solicitada no existe", httpRequest);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedError(Exception unexpectedException,
                                                                  HttpServletRequest httpRequest) {
        EXCEPTION_LOGGER.error("Error inesperado en {}", httpRequest.getRequestURI(), unexpectedException);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno", httpRequest);
    }

    protected ResponseEntity<ApiErrorResponse> buildErrorResponse(HttpStatus httpStatus, String message,
                                                                  HttpServletRequest httpRequest) {
        ApiErrorResponse errorResponse = ApiErrorResponse.of(
                httpStatus.value(), httpStatus.getReasonPhrase(), message, httpRequest.getRequestURI());
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }
}
