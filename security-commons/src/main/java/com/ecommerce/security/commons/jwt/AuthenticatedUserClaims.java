package com.ecommerce.security.commons.jwt;

import java.util.List;

/**
 * Información del usuario autenticado extraída de un JWT válido.
 */
public record AuthenticatedUserClaims(
        Long userIdentifier,
        String username,
        List<String> roles
) {

    public AuthenticatedUserClaims {
        roles = roles == null ? List.of() : List.copyOf(roles);
    }

    public boolean hasRole(String roleName) {
        return roles.contains(roleName);
    }
}
