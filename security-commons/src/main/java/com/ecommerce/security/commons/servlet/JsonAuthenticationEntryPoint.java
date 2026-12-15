package com.ecommerce.security.commons.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

/**
 * Responde 401 en JSON cuando la petición no trae un token válido.
 */
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final JsonErrorResponseWriter jsonErrorResponseWriter;

    public JsonAuthenticationEntryPoint(JsonErrorResponseWriter jsonErrorResponseWriter) {
        this.jsonErrorResponseWriter = jsonErrorResponseWriter;
    }

    @Override
    public void commence(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
                         AuthenticationException authenticationException) throws IOException {
        jsonErrorResponseWriter.writeError(httpRequest, httpResponse, HttpStatus.UNAUTHORIZED,
                "Se requiere un token de acceso válido");
    }
}
