package com.ecommerce.auth.application.dto.response;

import java.time.Instant;

public record UserProfileResponse(
        Long userIdentifier,
        String username,
        String email,
        String role,
        Instant createdAt
) {
}
