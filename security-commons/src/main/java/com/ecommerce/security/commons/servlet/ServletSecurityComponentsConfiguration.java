package com.ecommerce.security.commons.servlet;

import com.ecommerce.security.commons.jwt.JjwtTokenValidator;
import com.ecommerce.security.commons.jwt.JwtProperties;
import com.ecommerce.security.commons.jwt.JwtTokenValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra los componentes de seguridad JWT comunes para los microservicios servlet.
 * Cada servicio la importa con {@code @Import(ServletSecurityComponentsConfiguration.class)}.
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class ServletSecurityComponentsConfiguration {

    @Bean
    public JwtTokenValidator jwtTokenValidator(JwtProperties jwtProperties) {
        return new JjwtTokenValidator(jwtProperties);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenValidator jwtTokenValidator) {
        return new JwtAuthenticationFilter(jwtTokenValidator);
    }

    /**
     * Evita que Spring Boot registre el filtro JWT también como filtro global del contenedor:
     * solo debe ejecutarse dentro de la cadena de Spring Security.
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        FilterRegistrationBean<JwtAuthenticationFilter> filterRegistration = new FilterRegistrationBean<>(jwtAuthenticationFilter);
        filterRegistration.setEnabled(false);
        return filterRegistration;
    }

    @Bean
    public JsonErrorResponseWriter jsonErrorResponseWriter(ObjectMapper objectMapper) {
        return new JsonErrorResponseWriter(objectMapper);
    }

    @Bean
    public JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint(JsonErrorResponseWriter jsonErrorResponseWriter) {
        return new JsonAuthenticationEntryPoint(jsonErrorResponseWriter);
    }

    @Bean
    public JsonAccessDeniedHandler jsonAccessDeniedHandler(JsonErrorResponseWriter jsonErrorResponseWriter) {
        return new JsonAccessDeniedHandler(jsonErrorResponseWriter);
    }
}
