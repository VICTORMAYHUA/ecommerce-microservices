package com.ecommerce.auth.domain.exception;

public class UserAccountNotFoundException extends RuntimeException {

    public UserAccountNotFoundException(String username) {
        super("No existe una cuenta con el usuario: " + username);
    }
}
