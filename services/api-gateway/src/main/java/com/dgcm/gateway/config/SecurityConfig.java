package com.dgcm.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "dgcm.security")
public record SecurityConfig(
        boolean enabled,
        String jwtSecret,
        String issuer,
        String audience,
        long clockSkewSeconds,
        String tenantHeaderName,
        String userHeaderName,
        String rolesHeaderName,
        List<String> exemptPaths
) {
    public SecurityConfig {
        jwtSecret = (jwtSecret != null && !jwtSecret.isBlank())
                ? jwtSecret
                : "change-me-in-production-dgcm-gateway-signing-key-256-bits-min";
        issuer = (issuer != null && !issuer.isBlank()) ? issuer : "dgcm-identity-service";
        audience = (audience != null && !audience.isBlank()) ? audience : "dgcm-api";
        clockSkewSeconds = clockSkewSeconds >= 0 ? clockSkewSeconds : 30L;
        tenantHeaderName = (tenantHeaderName != null && !tenantHeaderName.isBlank()) ? tenantHeaderName : "X-Tenant-Id";
        userHeaderName = (userHeaderName != null && !userHeaderName.isBlank()) ? userHeaderName : "X-User-Id";
        rolesHeaderName = (rolesHeaderName != null && !rolesHeaderName.isBlank()) ? rolesHeaderName : "X-Roles";
        exemptPaths = exemptPaths != null ? List.copyOf(exemptPaths) : List.of(
                "/actuator/health",
                "/actuator/info",
                "/actuator/prometheus",
                "/api/v1/auth/login",
                "/api/v1/auth/refresh",
                "/fallback"
        );
    }
}