package com.ecommerce.auth.application.dto.response;

public record AuthenticationResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        String username,
        String role
) {
}
