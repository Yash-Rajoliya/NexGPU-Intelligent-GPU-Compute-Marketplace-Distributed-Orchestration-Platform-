package com.dgcm.gateway.security;

import com.dgcm.gateway.config.SecurityConfig;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.Optional;
import java.util.UUID;

@Component
public class TenantResolver {

    private final SecurityConfig securityConfig;

    public TenantResolver(SecurityConfig securityConfig) {
        this.securityConfig = securityConfig;
    }

    public Optional<String> resolveTenantId(ServerWebExchange exchange, JwtValidator.TokenPrincipal principal) {
        String headerTenant = exchange.getRequest().getHeaders().getFirst(securityConfig.tenantHeaderName());
        if (headerTenant != null && !headerTenant.isBlank()) {
            return Optional.of(headerTenant.trim());
        }
        if (principal != null && principal.tenantId() != null && !principal.tenantId().isBlank()) {
            return Optional.of(principal.tenantId().trim());
        }
        String queryTenant = exchange.getRequest().getQueryParams().getFirst("tenant_id");
        if (queryTenant != null && !queryTenant.isBlank()) {
            return Optional.of(queryTenant.trim());
        }
        return Optional.empty();
    }

    public boolean isValidTenantIdentifier(String tenantId) {
        if (tenantId == null || tenantId.isBlank()) {
            return false;
        }
        try {
            UUID.fromString(tenantId);
            return true;
        } catch (IllegalArgumentException ignored) {
            return tenantId.matches("^[a-zA-Z0-9._-]{3,128}$");
        }
    }

    public boolean isTenantMismatch(JwtValidator.TokenPrincipal principal, String resolvedTenantId) {
        if (principal == null || resolvedTenantId == null || resolvedTenantId.isBlank()) {
            return false;
        }
        if (principal.roles() != null && principal.roles().contains("PLATFORM_ADMIN")) {
            return false;
        }
        if (principal.tenantId() == null || principal.tenantId().isBlank()) {
            return true;
        }
        return !principal.tenantId().equalsIgnoreCase(resolvedTenantId);
    }

    public String resolveRateLimitClientKey(ServerWebExchange exchange, String tenantId) {
        if (tenantId != null && !tenantId.isBlank()) {
            return "tenant:" + tenantId.trim();
        }
        String forwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return "ip:" + forwardedFor.split(",")[0].trim();
        }
        var remoteAddress = exchange.getRequest().getRemoteAddress();
        if (remoteAddress != null && remoteAddress.getAddress() != null) {
            return "ip:" + remoteAddress.getAddress().getHostAddress();
        }
        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        return auth != null && !auth.isBlank() ? "tok:" + Integer.toHexString(auth.hashCode()) : "anon";
    }
}