package com.ecommerce.security.commons.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración del token JWT compartida por todos los microservicios.
 *
 * @param secretKey                    clave secreta en Base64 (mínimo 256 bits) para firmar con HMAC-SHA
 * @param accessTokenExpirationMinutes minutos de vigencia del token de acceso
 * @param issuer                       emisor esperado del token
 */
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        String secretKey,
        long accessTokenExpirationMinutes,
        String issuer
) {
}
