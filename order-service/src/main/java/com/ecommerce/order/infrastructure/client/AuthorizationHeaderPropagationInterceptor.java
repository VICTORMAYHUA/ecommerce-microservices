package com.ecommerce.order.infrastructure.client;

import com.ecommerce.security.commons.web.BearerTokenExtractor;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Reenvía el JWT de la petición original en cada llamada Feign, para que product-service
 * también pueda autenticar la operación.
 */
@Component
public class AuthorizationHeaderPropagationInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate outgoingRequestTemplate) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes servletRequestAttributes)) {
            return;
        }
        HttpServletRequest incomingRequest = servletRequestAttributes.getRequest();
        String authorizationHeaderValue = incomingRequest.getHeader(BearerTokenExtractor.AUTHORIZATION_HEADER_NAME);
        if (authorizationHeaderValue != null) {
            outgoingRequestTemplate.header(BearerTokenExtractor.AUTHORIZATION_HEADER_NAME, authorizationHeaderValue);
        }
    }
}
