package com.dgcm.identity.application;

import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.AuthenticationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {

    private final long refreshTokenTtlSeconds;
    private final Map<String, RefreshTokenRecord> tokensByHash = new ConcurrentHashMap<>();

    public TokenService(
            @Value("${security.jwt.refresh-expiration-seconds:86400}") long refreshTokenTtlSeconds
    ) {
        if (refreshTokenTtlSeconds <= 0) {
            throw new IllegalArgumentException("Refresh token TTL must be positive");
        }
        this.refreshTokenTtlSeconds = refreshTokenTtlSeconds;
    }

    public String issueRefreshToken(User user) {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(user.getId(), "user.id must not be null");
        Objects.requireNonNull(user.getTenantId(), "user.tenantId must not be null");

        purgeExpired();
        String rawToken = "dgcm_rt_" + UUID.randomUUID() + "_" + UUID.randomUUID().toString().replace("-", "");
        String hash = hashToken(rawToken);
        Instant now = Instant.now();

        RefreshTokenRecord record = new RefreshTokenRecord(
                UUID.randomUUID(),
                hash,
                user.getId(),
                user.getTenantId(),
                now,
                now.plusSeconds(refreshTokenTtlSeconds),
                false
        );
        tokensByHash.put(hash, record);
        return rawToken;
    }

    public RefreshTokenRecord validateAndConsume(String rawRefreshToken, UUID expectedTenantId) {
        purgeExpired();
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new AuthenticationException("Refresh token is required");
        }

        String hash = hashToken(rawRefreshToken.trim());
        RefreshTokenRecord existing = tokensByHash.get(hash);
        if (existing == null) {
            throw new AuthenticationException("Invalid or unknown refresh token");
        }

        if (existing.revoked()) {
            // Possible token reuse detected: revoke all tokens for this user
            revokeAllForUser(existing.tenantId(), existing.userId());
            throw new AuthenticationException("Refresh token has already been revoked");
        }

        if (Instant.now().isAfter(existing.expiresAt())) {
            tokensByHash.remove(hash);
            throw new AuthenticationException("Refresh token has expired");
        }

        if (expectedTenantId != null && !expectedTenantId.equals(existing.tenantId())) {
            throw new AuthenticationException("Refresh token tenant does not match requested tenant");
        }

        RefreshTokenRecord consumed = new RefreshTokenRecord(
                existing.tokenId(),
                existing.tokenHash(),
                existing.userId(),
                existing.tenantId(),
                existing.issuedAt(),
                existing.expiresAt(),
                true
        );
        tokensByHash.put(hash, consumed);
        return consumed;
    }

    public String rotateRefreshToken(RefreshTokenRecord previousRecord, User user) {
        if (previousRecord != null && previousRecord.tokenHash() != null) {
            RefreshTokenRecord revoked = new RefreshTokenRecord(
                    previousRecord.tokenId(),
                    previousRecord.tokenHash(),
                    previousRecord.userId(),
                    previousRecord.tenantId(),
                    previousRecord.issuedAt(),
                    previousRecord.expiresAt(),
                    true
            );
            tokensByHash.put(previousRecord.tokenHash(), revoked);
        }
        return issueRefreshToken(user);
    }

    public void revokeRefreshToken(String rawRefreshToken, UUID tenantId) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        String hash = hashToken(rawRefreshToken.trim());
        RefreshTokenRecord existing = tokensByHash.get(hash);
        if (existing != null) {
            if (tenantId != null && !tenantId.equals(existing.tenantId())) {
                throw new AuthenticationException("Cannot revoke refresh token belonging to another tenant");
            }
            tokensByHash.put(hash, new RefreshTokenRecord(
                    existing.tokenId(),
                    existing.tokenHash(),
                    existing.userId(),
                    existing.tenantId(),
                    existing.issuedAt(),
                    existing.expiresAt(),
                    true
            ));
        }
    }

    public void revokeAllForUser(UUID tenantId, UUID userId) {
        if (userId == null) {
            return;
        }
        tokensByHash.replaceAll((hash, record) -> {
            boolean matchesUser = userId.equals(record.userId());
            boolean matchesTenant = tenantId == null || tenantId.equals(record.tenantId());
            if (matchesUser && matchesTenant && !record.revoked()) {
                return new RefreshTokenRecord(
                        record.tokenId(),
                        record.tokenHash(),
                        record.userId(),
                        record.tenantId(),
                        record.issuedAt(),
                        record.expiresAt(),
                        true
                );
            }
            return record;
        });
    }

    private void purgeExpired() {
        Instant now = Instant.now();
        Iterator> iterator = tokensByHash.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, RefreshTokenRecord> entry = iterator.next();
            if (now.isAfter(entry.getValue().expiresAt().plusSeconds(60))) {
                iterator.remove();
            }
        }
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }

    public record RefreshTokenRecord(
            UUID tokenId,
            String tokenHash,
            UUID userId,
            UUID tenantId,
            Instant issuedAt,
            Instant expiresAt,
            boolean revoked
    ) {}
}