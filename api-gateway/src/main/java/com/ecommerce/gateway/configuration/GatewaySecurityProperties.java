package com.ecommerce.gateway.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Rutas que el gateway deja pasar sin token (login, registro, health checks).
 */
@ConfigurationProperties(prefix = "gateway.security")
public record GatewaySecurityProperties(List<String> publicPaths) {

    public GatewaySecurityProperties {
        publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
    }
}
