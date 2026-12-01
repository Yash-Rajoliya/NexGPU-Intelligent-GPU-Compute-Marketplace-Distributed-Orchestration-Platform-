package com.dgcm.gateway.security;

import com.dgcm.gateway.config.SecurityConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class JwtValidator {

    private final SecurityConfig securityConfig;
    private final SecretKey signingKey;

    public JwtValidator(SecurityConfig securityConfig) {
        this.securityConfig = securityConfig;
        byte[] keyBytes = securityConfig.jwtSecret().getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(ensureMinimumKeyLength(keyBytes));
    }

    public TokenPrincipal validateAndParse(String bearerToken) {
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            throw new InvalidTokenException("Missing or malformed Bearer token");
        }
        String token = bearerToken.substring(7).trim();
        if (token.isEmpty()) {
            throw new InvalidTokenException("Empty Bearer token");
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .clockSkewSeconds(securityConfig.clockSkewSeconds())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (securityConfig.issuer() != null && !securityConfig.issuer().isBlank()) {
                if (!Objects.equals(securityConfig.issuer(), claims.getIssuer())) {
                    throw new InvalidTokenException("Invalid JWT issuer");
                }
            }

            if (securityConfig.audience() != null && !securityConfig.audience().isBlank()) {
                var aud = claims.getAudience();
                if (aud == null || !aud.contains(securityConfig.audience())) {
                    throw new InvalidTokenException("Invalid JWT audience");
                }
            }

            String subject = claims.getSubject();
            String tenantId = claims.get("tenant_id", String.class);
            if (tenantId == null || tenantId.isBlank()) {
                tenantId = claims.get("tid", String.class);
            }

            List<String> roles = extractRoles(claims);
            return new TokenPrincipal(subject, tenantId, roles, claims);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException("JWT validation failed: " + ex.getMessage(), ex);
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> extractRoles(Claims claims) {
        Object rawRoles = claims.get("roles");
        if (rawRoles instanceof List<?> list) {
            return list.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .toList();
        }
        String roleString = claims.get("scope", String.class);
        if (roleString != null && !roleString.isBlank()) {
            return List.of(roleString.split("[\\s,]+"));
        }
        return Collections.emptyList();
    }

    private byte[] ensureMinimumKeyLength(byte[] input) {
        if (input.length >= 32) {
            return input;
        }
        byte[] padded = new byte[32];
        System.arraycopy(input, 0, padded, 0, input.length);
        for (int i = input.length; i < padded.length; i++) {
            padded[i] = (byte) ('0' + (i % 10));
        }
        return padded;
    }

    public record TokenPrincipal(
            String subject,
            String tenantId,
            List<String> roles,
            Claims claims
    ) {}

    public static class InvalidTokenException extends RuntimeException {
        public InvalidTokenException(String message) {
            super(message);
        }

        public InvalidTokenException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}