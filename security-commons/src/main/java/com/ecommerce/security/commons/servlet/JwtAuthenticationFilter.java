package com.ecommerce.security.commons.servlet;

import com.ecommerce.security.commons.jwt.AuthenticatedUserClaims;
import com.ecommerce.security.commons.jwt.InvalidJwtTokenException;
import com.ecommerce.security.commons.jwt.JwtTokenValidator;
import com.ecommerce.security.commons.web.BearerTokenExtractor;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Filtro que lee el JWT del encabezado Authorization y, si es válido, registra al usuario
 * en el contexto de seguridad de Spring. Si el token es inválido la petición continúa sin
 * autenticación y Spring Security responde 401 en los endpoints protegidos.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String SPRING_ROLE_PREFIX = "ROLE_";

    private final JwtTokenValidator jwtTokenValidator;

    public JwtAuthenticationFilter(JwtTokenValidator jwtTokenValidator) {
        this.jwtTokenValidator = jwtTokenValidator;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest httpRequest,
                                    HttpServletResponse httpResponse,
                                    FilterChain filterChain) throws ServletException, IOException {
        Optional<String> bearerToken = BearerTokenExtractor.extractToken(
                httpRequest.getHeader(BearerTokenExtractor.AUTHORIZATION_HEADER_NAME));

        bearerToken.ifPresent(accessToken -> authenticateRequest(accessToken, httpRequest));

        filterChain.doFilter(httpRequest, httpResponse);
    }

    private void authenticateRequest(String accessToken, HttpServletRequest httpRequest) {
        try {
            AuthenticatedUserClaims authenticatedUser = jwtTokenValidator.validateAndExtractClaims(accessToken);

            List<SimpleGrantedAuthority> grantedAuthorities = authenticatedUser.roles().stream()
                    .map(roleName -> new SimpleGrantedAuthority(SPRING_ROLE_PREFIX + roleName))
                    .toList();

            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(authenticatedUser.username(), accessToken, grantedAuthorities);
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpRequest));

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } catch (InvalidJwtTokenException invalidTokenException) {
            SecurityContextHolder.clearContext();
        }
    }
}
