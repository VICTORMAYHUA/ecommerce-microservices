package com.ecommerce.auth.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Datos del administrador inicial. Si la contraseña está vacía no se crea ningún administrador.
 */
@ConfigurationProperties(prefix = "application.initial-administrator")
public record AdministratorAccountProperties(
        String username,
        String email,
        String password
) {
}
