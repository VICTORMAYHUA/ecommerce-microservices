package com.ecommerce.gateway.filter;

import com.ecommerce.security.commons.jwt.AuthenticatedUserClaims;
import com.ecommerce.security.commons.jwt.InvalidJwtTokenException;
import com.ecommerce.security.commons.jwt.JwtTokenValidator;
import com.ecommerce.security.commons.web.ApiErrorResponse;
import com.ecommerce.security.commons.web.BearerTokenExtractor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Filtro global del gateway: toda petición a una ruta privada debe traer un JWT válido.
 * Si el token es válido, se reenvía la petición al microservicio con encabezados informativos
 * del usuario; si no, se responde 401 sin llegar al microservicio.
 */
@Component
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    public static final String AUTHENTICATED_USERNAME_HEADER = "X-Authenticated-Username";
    public static final String AUTHENTICATED_ROLES_HEADER = "X-Authenticated-Roles";

    private final JwtTokenValidator jwtTokenValidator;
    private final PublicPathMatcher publicPathMatcher;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationGlobalFilter(JwtTokenValidator jwtTokenValidator,
                                         PublicPathMatcher publicPathMatcher,
                                         ObjectMapper objectMapper) {
        this.jwtTokenValidator = jwtTokenValidator;
        this.publicPathMatcher = publicPathMatcher;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange serverWebExchange, GatewayFilterChain gatewayFilterChain) {
        ServerHttpRequest incomingRequest = serverWebExchange.getRequest();
        String requestPath = incomingRequest.getPath().value();

        if (publicPathMatcher.isPublicPath(requestPath)) {
            return gatewayFilterChain.filter(serverWebExchange);
        }

        Optional<String> bearerToken = BearerTokenExtractor.extractToken(
                incomingRequest.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));

        if (bearerToken.isEmpty()) {
            return writeUnauthorizedResponse(serverWebExchange, "Se requiere el encabezado Authorization: Bearer <token>");
        }

        try {
            AuthenticatedUserClaims authenticatedUser = jwtTokenValidator.validateAndExtractClaims(bearerToken.get());
            ServerHttpRequest enrichedRequest = incomingRequest.mutate()
                    .headers(forwardedHeaders -> {
                        forwardedHeaders.set(AUTHENTICATED_USERNAME_HEADER, authenticatedUser.username());
                        forwardedHeaders.set(AUTHENTICATED_ROLES_HEADER, String.join(",", authenticatedUser.roles()));
                    })
                    .build();
            return gatewayFilterChain.filter(serverWebExchange.mutate().request(enrichedRequest).build());
        } catch (InvalidJwtTokenException invalidTokenException) {
            return writeUnauthorizedResponse(serverWebExchange, invalidTokenException.getMessage());
        }
    }

    private Mono<Void> writeUnauthorizedResponse(ServerWebExchange serverWebExchange, String errorMessage) {
        ServerHttpResponse outgoingResponse = serverWebExchange.getResponse();
        outgoingResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
        outgoingResponse.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        ApiErrorResponse errorResponse = ApiErrorResponse.of(
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                errorMessage,
                serverWebExchange.getRequest().getPath().value());

        try {
            byte[] responseBodyBytes = objectMapper.writeValueAsBytes(errorResponse);
            DataBuffer responseBodyBuffer = outgoingResponse.bufferFactory().wrap(responseBodyBytes);
            return outgoingResponse.writeWith(Mono.just(responseBodyBuffer));
        } catch (JsonProcessingException serializationException) {
            byte[] fallbackBodyBytes = errorMessage.getBytes(StandardCharsets.UTF_8);
            return outgoingResponse.writeWith(Mono.just(outgoingResponse.bufferFactory().wrap(fallbackBodyBytes)));
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
