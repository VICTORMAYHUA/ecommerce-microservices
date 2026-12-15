package com.ecommerce.security.commons.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;
import java.util.List;

/**
 * Implementación de {@link JwtTokenValidator} basada en la librería JJWT.
 */
public class JjwtTokenValidator implements JwtTokenValidator {

    private final SecretKey signingKey;
    private final String expectedIssuer;

    public JjwtTokenValidator(JwtProperties jwtProperties) {
        this.signingKey = JwtSigningKeyFactory.createSigningKey(jwtProperties.secretKey());
        this.expectedIssuer = jwtProperties.issuer();
    }

    @Override
    public AuthenticatedUserClaims validateAndExtractClaims(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new InvalidJwtTokenException("El token de acceso es obligatorio");
        }
        try {
            Claims tokenClaims = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(expectedIssuer)
                    .build()
                    .parseSignedClaims(accessToken)
                    .getPayload();

            return new AuthenticatedUserClaims(
                    tokenClaims.get(JwtClaimNames.USER_IDENTIFIER, Long.class),
                    tokenClaims.getSubject(),
                    extractRoles(tokenClaims)
            );
        } catch (JwtException | IllegalArgumentException tokenParsingException) {
            throw new InvalidJwtTokenException("El token de acceso es inválido o ha expirado", tokenParsingException);
        }
    }

    private List<String> extractRoles(Claims tokenClaims) {
        Object rolesClaimValue = tokenClaims.get(JwtClaimNames.ROLES);
        if (rolesClaimValue instanceof List<?> rolesList) {
            return rolesList.stream()
                    .map(String::valueOf)
                    .toList();
        }
        return List.of();
    }
}
