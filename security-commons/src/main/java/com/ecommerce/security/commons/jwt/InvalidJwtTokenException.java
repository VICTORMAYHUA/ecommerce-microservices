package com.ecommerce.security.commons.jwt;

/**
 * Se lanza cuando un token JWT está vencido, mal formado o tiene una firma inválida.
 */
public class InvalidJwtTokenException extends RuntimeException {

    public InvalidJwtTokenException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidJwtTokenException(String message) {
        super(message);
    }
}
