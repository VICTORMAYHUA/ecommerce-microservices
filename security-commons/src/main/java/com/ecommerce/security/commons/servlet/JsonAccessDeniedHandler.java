package com.ecommerce.security.commons.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

/**
 * Responde 403 en JSON cuando el usuario autenticado no tiene el rol necesario.
 */
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

    private final JsonErrorResponseWriter jsonErrorResponseWriter;

    public JsonAccessDeniedHandler(JsonErrorResponseWriter jsonErrorResponseWriter) {
        this.jsonErrorResponseWriter = jsonErrorResponseWriter;
    }

    @Override
    public void handle(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
                       AccessDeniedException accessDeniedException) throws IOException {
        jsonErrorResponseWriter.writeError(httpRequest, httpResponse, HttpStatus.FORBIDDEN,
                "No tiene permisos para realizar esta operación");
    }
}
