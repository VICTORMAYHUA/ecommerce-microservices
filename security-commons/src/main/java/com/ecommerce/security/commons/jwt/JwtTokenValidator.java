package com.ecommerce.security.commons.jwt;

/**
 * Contrato para validar un JWT y obtener la información del usuario.
 * Los consumidores dependen de esta abstracción y no de la librería concreta (principio de inversión de dependencias).
 */
public interface JwtTokenValidator {

    /**
     * Valida firma, vigencia y emisor del token.
     *
     * @throws InvalidJwtTokenException si el token no es válido
     */
    AuthenticatedUserClaims validateAndExtractClaims(String accessToken);
}
