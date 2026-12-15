package com.ecommerce.auth.application.port;

import com.ecommerce.auth.domain.model.UserAccount;

/**
 * Puerto de salida: la capa de aplicación no conoce la librería que firma el token.
 */
public interface AccessTokenGenerator {

    GeneratedAccessToken generateAccessToken(UserAccount userAccount);
}
