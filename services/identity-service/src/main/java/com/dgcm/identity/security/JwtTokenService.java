package com.dgcm.identity.api.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.dgcm.identity.domain.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

@Service
public class JwtTokenService {

    private final SecretKey signingKey;
    private final String issuer;
    private final String audience;
    private final long expirationSeconds;

    public JwtTokenService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.issuer:dgcm-identity}") String issuer,
            @Value("${security.jwt.audience:gpu-marketplace}") String audience,
            @Value("${security.jwt.expiration-seconds:3600}")
            long expirationSeconds) {

        if (secret.length() < 32) {
            throw new IllegalArgumentException(
                "JWT secret must contain at least 32 characters");
        }

        this.signingKey = Keys.hmacShaKeyFor(
            secret.getBytes(StandardCharsets.UTF_8));
        this.issuer = issuer;
        this.audience = audience;
        this.expirationSeconds = expirationSeconds;
    }

    public String createToken(
            User user,
            List<String> roles) {

        Instant now = Instant.now();
        Instant expiration =
            now.plusSeconds(expirationSeconds);

        return Jwts.builder()
            .issuer(issuer)
            .audience().add(audience).and()
            .subject(user.getId().toString())
            .claim("tenant_id", user.getTenantId().toString())
            .claim("roles", roles)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiration))
            .id(UUID.randomUUID().toString())
            .signWith(signingKey)
            .compact();
    }

    public Optional<TokenClaims> parse(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();

            List<String> roles =
                claims.get("roles", List.class);

            return Optional.of(
                new TokenClaims(
                    UUID.fromString(claims.getSubject()),
                    UUID.fromString(
                        claims.get("tenant_id", String.class)),
                    roles == null ? List.of() : roles
                )
            );
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public record TokenClaims(
        UUID userId,
        UUID tenantId,
        List<String> roles
    ) {}
}