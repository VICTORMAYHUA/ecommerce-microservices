package com.ecommerce.security.commons.jwt;

/**
 * Nombres de los claims personalizados que viajan dentro del JWT.
 */
public final class JwtClaimNames {

    public static final String USER_IDENTIFIER = "userId";
    public static final String ROLES = "roles";

    private JwtClaimNames() {
        throw new UnsupportedOperationException("Clase de constantes: no debe instanciarse");
    }
}
