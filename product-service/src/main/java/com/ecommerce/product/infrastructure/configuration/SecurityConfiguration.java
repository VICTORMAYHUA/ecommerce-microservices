package com.ecommerce.product.infrastructure.configuration;

import com.ecommerce.security.commons.servlet.JsonAccessDeniedHandler;
import com.ecommerce.security.commons.servlet.JsonAuthenticationEntryPoint;
import com.ecommerce.security.commons.servlet.JwtAuthenticationFilter;
import com.ecommerce.security.commons.servlet.ServletSecurityComponentsConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * El microservicio vuelve a validar el JWT aunque ya lo haya hecho el gateway (defensa en profundidad).
 */
@Configuration
@EnableMethodSecurity
@Import(ServletSecurityComponentsConfiguration.class)
public class SecurityConfiguration {

    private static final String ADMINISTRATOR_ROLE = "ADMIN";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter,
                                                   JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint,
                                                   JsonAccessDeniedHandler jsonAccessDeniedHandler) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sessionConfigurer -> sessionConfigurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorizationRegistry -> authorizationRegistry
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/products/*/stock/decrease").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/products").hasRole(ADMINISTRATOR_ROLE)
                        .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole(ADMINISTRATOR_ROLE)
                        .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole(ADMINISTRATOR_ROLE)
                        .anyRequest().authenticated())
                .exceptionHandling(exceptionConfigurer -> exceptionConfigurer
                        .authenticationEntryPoint(jsonAuthenticationEntryPoint)
                        .accessDeniedHandler(jsonAccessDeniedHandler))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
