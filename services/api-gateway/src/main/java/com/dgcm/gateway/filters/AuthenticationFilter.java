package com.dgcm.gateway.filters;

import com.dgcm.gateway.config.SecurityConfig;
import com.dgcm.gateway.security.JwtValidator;
import com.dgcm.gateway.security.TenantResolver;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    public static final String PRINCIPAL_ATTR = "dgcm.principal";
    public static final String TENANT_ATTR = "dgcm.tenantId";

    private final SecurityConfig securityConfig;
    private final JwtValidator jwtValidator;
    private final TenantResolver tenantResolver;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public AuthenticationFilter(
            SecurityConfig securityConfig,
            JwtValidator jwtValidator,
            TenantResolver tenantResolver
    ) {
        this.securityConfig = securityConfig;
        this.jwtValidator = jwtValidator;
        this.tenantResolver = tenantResolver;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!securityConfig.enabled() || exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        String path = exchange.getRequest().getURI().getPath();
        if (isExempt(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        JwtValidator.TokenPrincipal principal;
        try {
            principal = jwtValidator.validateAndParse(authHeader);
        } catch (JwtValidator.InvalidTokenException ex) {
            String errorCode = ex.isExpired() ? "TOKEN_EXPIRED" : "UNAUTHORIZED";
            return unauthorized(exchange, errorCode, ex.getMessage());
        }

        Optional<String> tenantOpt = tenantResolver.resolveTenantId(exchange, principal);
        if (tenantOpt.isEmpty() || !tenantResolver.isValidTenantIdentifier(tenantOpt.get())) {
            return unauthorized(exchange, "INVALID_TENANT", "Missing or invalid tenant identifier");
        }

        String tenantId = tenantOpt.get();
        if (tenantResolver.isTenantMismatch(principal, tenantId)) {
            return forbidden(exchange, "TENANT_MISMATCH", "Token tenant does not match requested tenant context");
        }

        exchange.getAttributes().put(PRINCIPAL_ATTR, principal);
        exchange.getAttributes().put(TENANT_ATTR, tenantId);

        String rolesCsv = principal.roles() != null ? String.join(",", principal.roles()) : "";
        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(securityConfig.tenantHeaderName());
                    headers.remove(securityConfig.userHeaderName());
                    headers.remove(securityConfig.rolesHeaderName());
                    headers.set(securityConfig.tenantHeaderName(), tenantId);
                    if (principal.subject() != null) {
                        headers.set(securityConfig.userHeaderName(), principal.subject());
                    }
                    headers.set(securityConfig.rolesHeaderName(), rolesCsv);
                })
                .build();

        return chain.filter(exchange.mutate().request(mutated).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    private boolean isExempt(String path) {
        return securityConfig.exemptPaths().stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String code, String message) {
        exchange.getResponse().getHeaders().set(
                HttpHeaders.WWW_AUTHENTICATE,
                "Bearer realm=\"dgcm-api\", error=\"" + code.toLowerCase() + "\""
        );
        return writeErrorResponse(exchange, HttpStatus.UNAUTHORIZED, code, message);
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String code, String message) {
        return writeErrorResponse(exchange, HttpStatus.FORBIDDEN, code, message);
    }

    private Mono<Void> writeErrorResponse(
            ServerWebExchange exchange,
            HttpStatus status,
            String code,
            String message
    ) {
        var response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.empty();
        }
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String correlationId = exchange.getAttributeOrDefault(CorrelationIdFilter.CORRELATION_ATTR, "");
        String body = String.format(
                "{\"error\":\"%s\",\"message\":\"%s\",\"status\":%d,\"correlationId\":\"%s\"}",
                escapeJson(code),
                escapeJson(message),
                status.value(),
                escapeJson(correlationId)
        );
        var buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}