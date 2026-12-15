package com.ecommerce.gateway.filter;

import com.ecommerce.gateway.configuration.GatewaySecurityProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

/**
 * Decide si una ruta es pública (no necesita JWT). Responsabilidad única: comparar rutas.
 */
@Component
public class PublicPathMatcher {

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
    private final GatewaySecurityProperties gatewaySecurityProperties;

    public PublicPathMatcher(GatewaySecurityProperties gatewaySecurityProperties) {
        this.gatewaySecurityProperties = gatewaySecurityProperties;
    }

    public boolean isPublicPath(String requestPath) {
        return gatewaySecurityProperties.publicPaths().stream()
                .anyMatch(publicPathPattern -> antPathMatcher.match(publicPathPattern, requestPath));
    }
}
