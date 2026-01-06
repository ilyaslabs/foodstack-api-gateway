package io.github.ilyaslabs.foodstack.gateway;

import io.github.ilyaslabs.foodstack.security.guard.JwtConstants;
import io.github.ilyaslabs.foodstack.security.guard.SecurityHeaders;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Optional;

/**
 * A global filter for processing HTTP requests in a Spring Cloud Gateway application.
 * <p>
 * This filter operates on HTTP requests to:
 * - Remove designated security headers from the HTTP request.
 * - Add custom headers such as user-specific and scope-specific information
 *   extracted from the authenticated user's JWT token.
 *
 * The filter intercepts inbound requests and modifies the request headers based on
 * the authentication context before forwarding the request to the downstream services.
 */
@Component
@Order(-1)
class HeaderFilter implements GlobalFilter {

    /**
     * Remove security headers from the request.
     *
     * @param headers HttpHeaders
     */
    private static void removeSecurityHeaders(HttpHeaders headers) {
        Arrays.asList(SecurityHeaders.values())
                .forEach(header -> headers.remove(header.getName()));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        // Remove security headers
        var request = exchange.getRequest().mutate()
                .headers(HeaderFilter::removeSecurityHeaders)
                .header(SecurityHeaders.X_API_GATEWAY.getName(), "true") // means the request is coming from API Gateway
                ;

        Mono<ServerHttpRequest.Builder> builderMono = exchange.getPrincipal()
                .cast(JwtAuthenticationToken.class)
                .map(JwtAuthenticationToken::getToken)
                .map(jwt ->
                        // add scope header to request from security context
                        request
                                .header(SecurityHeaders.X_SCOPES.getName(), jwt.getClaimAsString(JwtConstants.KEY_SCOPE_CLAIM))
                                .header(SecurityHeaders.X_USER_ID.getName(), jwt.getSubject())
                ).switchIfEmpty(Mono.just(request));

        return builderMono.flatMap(ex -> chain.filter(exchange.mutate().request(request.build()).build()));
    }
}
