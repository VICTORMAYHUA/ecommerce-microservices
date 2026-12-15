package com.ecommerce.security.commons.servlet;

import com.ecommerce.security.commons.web.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;

/**
 * Escribe un {@link ApiErrorResponse} en formato JSON directamente en la respuesta HTTP.
 * Lo usan los manejadores de seguridad, que se ejecutan antes de llegar a los controladores.
 */
public class JsonErrorResponseWriter {

    private final ObjectMapper objectMapper;

    public JsonErrorResponseWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void writeError(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
                           HttpStatus httpStatus, String message) throws IOException {
        ApiErrorResponse errorResponse = ApiErrorResponse.of(
                httpStatus.value(), httpStatus.getReasonPhrase(), message, httpRequest.getRequestURI());

        httpResponse.setStatus(httpStatus.value());
        httpResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        httpResponse.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(httpResponse.getOutputStream(), errorResponse);
    }
}
