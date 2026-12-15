package com.ecommerce.security.commons.jwt;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

/**
 * Construye la clave HMAC usada para firmar y verificar tokens a partir del secreto en Base64.
 */
public final class JwtSigningKeyFactory {

    private static final int MINIMUM_SECRET_KEY_BYTES = 32;

    private JwtSigningKeyFactory() {
        throw new UnsupportedOperationException("Clase utilitaria: no debe instanciarse");
    }

    public static SecretKey createSigningKey(String base64EncodedSecretKey) {
        if (base64EncodedSecretKey == null || base64EncodedSecretKey.isBlank()) {
            throw new IllegalStateException("La propiedad security.jwt.secret-key (JWT_SECRET_KEY) es obligatoria");
        }
        byte[] secretKeyBytes = Decoders.BASE64.decode(base64EncodedSecretKey);
        if (secretKeyBytes.length < MINIMUM_SECRET_KEY_BYTES) {
            throw new IllegalStateException("La clave JWT debe tener al menos 256 bits (32 bytes)");
        }
        return Keys.hmacShaKeyFor(secretKeyBytes);
    }
}
