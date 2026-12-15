package com.ecommerce.security.commons.web;

import java.util.Optional;

/**
 * Extrae el token del encabezado HTTP "Authorization: Bearer &lt;token&gt;".
 */
public final class BearerTokenExtractor {

    public static final String AUTHORIZATION_HEADER_NAME = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private BearerTokenExtractor() {
        throw new UnsupportedOperationException("Clase utilitaria: no debe instanciarse");
    }

    public static Optional<String> extractToken(String authorizationHeaderValue) {
        if (authorizationHeaderValue == null || !authorizationHeaderValue.startsWith(BEARER_PREFIX)) {
            return Optional.empty();
        }
        String accessToken = authorizationHeaderValue.substring(BEARER_PREFIX.length()).trim();
        return accessToken.isEmpty() ? Optional.empty() : Optional.of(accessToken);
    }
}
