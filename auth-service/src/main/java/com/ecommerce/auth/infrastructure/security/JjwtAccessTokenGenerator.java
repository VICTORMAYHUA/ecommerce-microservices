package com.ecommerce.auth.infrastructure.security;

import com.ecommerce.auth.application.port.AccessTokenGenerator;
import com.ecommerce.auth.application.port.GeneratedAccessToken;
import com.ecommerce.auth.domain.model.UserAccount;
import com.ecommerce.security.commons.jwt.JwtClaimNames;
import com.ecommerce.security.commons.jwt.JwtProperties;
import com.ecommerce.security.commons.jwt.JwtSigningKeyFactory;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Genera tokens JWT firmados con HMAC-SHA usando la librería JJWT.
 */
@Component
public class JjwtAccessTokenGenerator implements AccessTokenGenerator {

    private final SecretKey signingKey;
    private final JwtProperties jwtProperties;

    public JjwtAccessTokenGenerator(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = JwtSigningKeyFactory.createSigningKey(jwtProperties.secretKey());
    }

    @Override
    public GeneratedAccessToken generateAccessToken(UserAccount userAccount) {
        Duration tokenLifetime = Duration.ofMinutes(jwtProperties.accessTokenExpirationMinutes());
        Instant issuedAtInstant = Instant.now();
        Instant expirationInstant = issuedAtInstant.plus(tokenLifetime);

        String tokenValue = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(jwtProperties.issuer())
                .subject(userAccount.getUsername())
                .claim(JwtClaimNames.USER_IDENTIFIER, userAccount.getId())
                .claim(JwtClaimNames.ROLES, List.of(userAccount.getRole().name()))
                .issuedAt(Date.from(issuedAtInstant))
                .expiration(Date.from(expirationInstant))
                .signWith(signingKey)
                .compact();

        return new GeneratedAccessToken(tokenValue, tokenLifetime.toSeconds());
    }
}
