package com.ecommerce.security.commons.jwt;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JjwtTokenValidatorTest {

    private static final String TEST_SECRET_KEY = "dGVzdC1zZWNyZXQta2V5LXBhcmEtcHJ1ZWJhcy11bml0YXJpYXMtMjU2LWJpdHM=";
    private static final String TEST_ISSUER = "ecommerce-auth-service";

    private final JwtProperties jwtProperties = new JwtProperties(TEST_SECRET_KEY, 60, TEST_ISSUER);
    private final JjwtTokenValidator jwtTokenValidator = new JjwtTokenValidator(jwtProperties);
    private final SecretKey signingKey = JwtSigningKeyFactory.createSigningKey(TEST_SECRET_KEY);

    @Test
    void shouldExtractClaimsWhenTokenIsValid() {
        String validAccessToken = buildToken(TEST_ISSUER, Instant.now().plus(10, ChronoUnit.MINUTES));

        AuthenticatedUserClaims authenticatedUser = jwtTokenValidator.validateAndExtractClaims(validAccessToken);

        assertThat(authenticatedUser.username()).isEqualTo("maria.lopez");
        assertThat(authenticatedUser.userIdentifier()).isEqualTo(15L);
        assertThat(authenticatedUser.roles()).containsExactly("USER");
    }

    @Test
    void shouldRejectExpiredToken() {
        String expiredAccessToken = buildToken(TEST_ISSUER, Instant.now().minus(1, ChronoUnit.MINUTES));

        assertThatThrownBy(() -> jwtTokenValidator.validateAndExtractClaims(expiredAccessToken))
                .isInstanceOf(InvalidJwtTokenException.class);
    }

    @Test
    void shouldRejectTokenFromUnexpectedIssuer() {
        String foreignAccessToken = buildToken("otro-emisor", Instant.now().plus(10, ChronoUnit.MINUTES));

        assertThatThrownBy(() -> jwtTokenValidator.validateAndExtractClaims(foreignAccessToken))
                .isInstanceOf(InvalidJwtTokenException.class);
    }

    @Test
    void shouldRejectMalformedToken() {
        assertThatThrownBy(() -> jwtTokenValidator.validateAndExtractClaims("token-mal-formado"))
                .isInstanceOf(InvalidJwtTokenException.class);
    }

    private String buildToken(String issuer, Instant expirationInstant) {
        return Jwts.builder()
                .subject("maria.lopez")
                .issuer(issuer)
                .claim(JwtClaimNames.USER_IDENTIFIER, 15L)
                .claim(JwtClaimNames.ROLES, List.of("USER"))
                .issuedAt(Date.from(Instant.now().minus(2, ChronoUnit.MINUTES)))
                .expiration(Date.from(expirationInstant))
                .signWith(signingKey)
                .compact();
    }
}
