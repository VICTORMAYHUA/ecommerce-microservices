package com.ecommerce.auth.application.port;

/**
 * Token generado junto con su tiempo de vida.
 */
public record GeneratedAccessToken(String tokenValue, long expiresInSeconds) {
}
