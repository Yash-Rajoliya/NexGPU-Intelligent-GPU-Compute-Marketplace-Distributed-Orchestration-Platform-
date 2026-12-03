package com.dgcm.gateway.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "dgcm.security")
public record SecurityConfig(
        boolean enabled,
        @NotBlank String jwtSecret,
        String issuer,
        String audience,
        long clockSkewSeconds,
        @NotBlank String tenantHeaderName,
        @NotBlank String userHeaderName,
        @NotBlank String rolesHeaderName,
        List<String> exemptPaths
) {
    public SecurityConfig {
        jwtSecret = (jwtSecret != null && !jwtSecret.isBlank())
                ? jwtSecret
                : "change-me-in-production-dgcm-gateway-signing-key-256-bits-min";
        issuer = (issuer != null && !issuer.isBlank()) ? issuer.trim() : "dgcm-identity-service";
        audience = (audience != null && !audience.isBlank()) ? audience.trim() : "dgcm-api";
        clockSkewSeconds = clockSkewSeconds >= 0 ? clockSkewSeconds : 30L;
        tenantHeaderName = (tenantHeaderName != null && !tenantHeaderName.isBlank()) ? tenantHeaderName.trim() : "X-Tenant-Id";
        userHeaderName = (userHeaderName != null && !userHeaderName.isBlank()) ? userHeaderName.trim() : "X-User-Id";
        rolesHeaderName = (rolesHeaderName != null && !rolesHeaderName.isBlank()) ? rolesHeaderName.trim() : "X-Roles";
        exemptPaths = exemptPaths != null ? List.copyOf(exemptPaths) : List.of(
                "/actuator/health",
                "/actuator/info",
                "/actuator/prometheus",
                "/api/v1/auth/login",
                "/api/v1/auth/refresh",
                "/fallback",
                "/fallback/**"
        );
    }
}