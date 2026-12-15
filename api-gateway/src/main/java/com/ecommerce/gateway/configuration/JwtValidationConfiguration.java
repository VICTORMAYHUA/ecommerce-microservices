package com.ecommerce.gateway.configuration;

import com.ecommerce.security.commons.jwt.JjwtTokenValidator;
import com.ecommerce.security.commons.jwt.JwtProperties;
import com.ecommerce.security.commons.jwt.JwtTokenValidator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtValidationConfiguration {

    @Bean
    public JwtTokenValidator jwtTokenValidator(JwtProperties jwtProperties) {
        return new JjwtTokenValidator(jwtProperties);
    }
}
