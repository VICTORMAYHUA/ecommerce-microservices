package com.ecommerce.order.application.dto.request;

/**
 * Quién hace la petición. Lo construye la capa de presentación a partir del JWT
 * para que la capa de aplicación no dependa de Spring Security.
 */
public record AuthenticatedRequester(String username, boolean administrator) {
}
