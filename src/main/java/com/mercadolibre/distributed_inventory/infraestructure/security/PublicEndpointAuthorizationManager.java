package com.mercadolibre.distributed_inventory.infraestructure.security;

import com.mercadolibre.distributed_inventory.shared.utils.PublicEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.function.Supplier;

@Slf4j
@Component
public class PublicEndpointAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext context) {
        HttpServletRequest request = context.getRequest();

        if (isPublicEndpoint(request)) {
            log.debug("Granting access to public endpoint: {}", request.getRequestURI());
            return new AuthorizationDecision(true);
        }

        Authentication auth = authentication.get();
        boolean isAuthenticated = auth != null && auth.isAuthenticated() &&
                !"anonymousUser".equals(auth.getPrincipal());

        if (isAuthenticated) {
            log.debug("Granting access to authenticated user: {}", auth.getName());
            return new AuthorizationDecision(true);
        }

        log.debug("Denying access to unauthenticated request: {}", request.getRequestURI());
        return new AuthorizationDecision(false);
    }

    private boolean isPublicEndpoint(HttpServletRequest request) {
        try {
            HandlerExecutionChain handlerChain = handlerMapping.getHandler(request);
            if (handlerChain != null && handlerChain.getHandler() instanceof HandlerMethod) {
                HandlerMethod handlerMethod = (HandlerMethod) handlerChain.getHandler();
                Method method = handlerMethod.getMethod();
                Class<?> controllerClass = handlerMethod.getBeanType();

                PublicEndpoint methodAnnotation = AnnotationUtils.findAnnotation(method, PublicEndpoint.class);
                if (methodAnnotation != null) {
                    log.debug("Method {} has @PublicEndpoint annotation", method.getName());
                    return true;
                }

                PublicEndpoint classAnnotation = AnnotationUtils.findAnnotation(controllerClass, PublicEndpoint.class);
                if (classAnnotation != null) {
                    log.debug("Controller {} has @PublicEndpoint annotation", controllerClass.getSimpleName());
                    return true;
                }
            }
        } catch (Exception e) {
            log.debug("Error checking for PublicEndpoint annotation: {}", e.getMessage());
        }
        return false;
    }
}