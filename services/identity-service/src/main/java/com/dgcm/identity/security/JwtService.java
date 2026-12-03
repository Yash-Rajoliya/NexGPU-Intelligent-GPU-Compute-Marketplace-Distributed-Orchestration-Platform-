package com.dgcm.identity.security;

import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.AuthenticationException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final String issuer;
    private final String audience;
    private final long accessTokenExpirationSeconds;
    private final long clockSkewSeconds;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.issuer:dgcm-identity}") String issuer,
            @Value("${security.jwt.audience:gpu-marketplace}") String audience,
            @Value("${security.jwt.expiration-seconds:3600}") long accessTokenExpirationSeconds,
            @Value("${security.jwt.clock-skew-seconds:30}") long clockSkewSeconds
    ) {
        if (secret == null || secret.trim().length() < 32) {
            throw new IllegalArgumentException("JWT secret must contain at least 32 characters");
        }
        if (accessTokenExpirationSeconds <= 0) {
            throw new IllegalArgumentException("JWT expiration-seconds must be positive");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.trim().getBytes(StandardCharsets.UTF_8));
        this.issuer = issuer != null && !issuer.isBlank() ? issuer.trim() : "dgcm-identity";
        this.audience = audience != null && !audience.isBlank() ? audience.trim() : "gpu-marketplace";
        this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
        this.clockSkewSeconds = Math.max(0L, clockSkewSeconds);
    }

    public String createAccessToken(User user, List<String> roles) {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(user.getId(), "user.id must not be null");
        Objects.requireNonNull(user.getTenantId(), "user.tenantId must not be null");

        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(accessTokenExpirationSeconds);
        List<String> normalizedRoles = roles == null ? Collections.emptyList() : roles;

        return Jwts.builder()
                .issuer(issuer)
                .audience().add(audience).and()
                .subject(user.getId().toString())
                .claim("tenant_id", user.getTenantId().toString())
                .claim("email", user.getEmail())
                .claim("roles", normalizedRoles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .id(UUID.randomUUID().toString())
                .signWith(signingKey)
                .compact();
    }

    public TokenClaims validateAndParse(String token) {
        if (token == null || token.isBlank()) {
            throw new AuthenticationException("Bearer token must not be blank");
        }
        String normalized = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();
        if (normalized.isEmpty()) {
            throw new AuthenticationException("Bearer token is empty");
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(issuer)
                    .clockSkewSeconds(clockSkewSeconds)
                    .build()
                    .parseSignedClaims(normalized)
                    .getPayload();

            var aud = claims.getAudience();
            if (aud == null || !aud.contains(audience)) {
                throw new AuthenticationException("Invalid JWT audience");
            }

            UUID userId = UUID.fromString(claims.getSubject());
            String tenantClaim = claims.get("tenant_id", String.class);
            if (tenantClaim == null || tenantClaim.isBlank()) {
                throw new AuthenticationException("JWT missing tenant_id claim");
            }
            UUID tenantId = UUID.fromString(tenantClaim.trim());

            List<String> roles = extractRoles(claims);
            Instant expiresAt = claims.getExpiration() != null ? claims.getExpiration().toInstant() : Instant.EPOCH;

            return new TokenClaims(userId, tenantId, roles, expiresAt);
        } catch (ExpiredJwtException ex) {
            throw new AuthenticationException("JWT access token has expired", ex);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new AuthenticationException("Invalid JWT access token", ex);
        }
    }

    public Optional<TokenClaims> parse(String token) {
        try {
            return Optional.of(validateAndParse(token));
        } catch (AuthenticationException ex) {
            return Optional.empty();
        }
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationSeconds;
    }

    @SuppressWarnings("unchecked")
    private List<String> extractRoles(Claims claims) {
        Object rawRoles = claims.get("roles");
        if (rawRoles instanceof List<?> list) {
            return list.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .toList();
        }
        return Collections.emptyList();
    }

    public record TokenClaims(
            UUID userId,
            UUID tenantId,
            List<String> roles,
            Instant expiresAt
    ) {}
}