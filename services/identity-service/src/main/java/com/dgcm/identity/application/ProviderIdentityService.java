package com.dgcm.identity.application;

import com.dgcm.identity.domain.Provider;
import com.dgcm.identity.exception.AuthenticationException;
import com.dgcm.identity.repository.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class ProviderIdentityService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "REGISTERING",
            "ACTIVE",
            "DEGRADED",
            "OFFLINE",
            "SUSPENDED",
            "DECOMMISSIONED"
    );

    private static final Set<String> ALLOWED_TRUST_LEVELS = Set.of(
            "UNTRUSTED",
            "STANDARD",
            "TRUSTED",
            "VERIFIED"
    );

    private final ProviderRepository providerRepository;

    public ProviderIdentityService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    @Transactional
    public Provider registerOrUpdateProvider(
            UUID tenantId,
            String providerKey,
            String name,
            String endpoint,
            String regionCode,
            String trustLevel
    ) {
        Objects.requireNonNull(tenantId, "tenantId is required");
        String normalizedKey = normalizeKey(providerKey);
        if (normalizedKey == null || normalizedKey.isBlank()) {
            throw new IllegalArgumentException("providerKey must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Provider name must not be blank");
        }

        String resolvedTrust = (trustLevel == null || trustLevel.isBlank())
                ? "STANDARD"
                : trustLevel.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_TRUST_LEVELS.contains(resolvedTrust)) {
            throw new IllegalArgumentException("Unsupported provider trust level: " + resolvedTrust);
        }

        return providerRepository.findByProviderKey(normalizedKey)
                .map(existing -> {
                    if (!tenantId.equals(existing.getTenantId())) {
                        throw new AuthenticationException(
                                "Provider key '" + normalizedKey + "' is already registered under another tenant"
                        );
                    }
                    if ("DECOMMISSIONED".equalsIgnoreCase(existing.getStatus())) {
                        throw new AuthenticationException(
                                "Cannot reactivate decommissioned provider '" + normalizedKey + "'"
                        );
                    }
                    existing.setName(name.trim());
                    if (endpoint != null && !endpoint.isBlank()) {
                        existing.setEndpoint(endpoint.trim());
                    }
                    if (regionCode != null && !regionCode.isBlank()) {
                        existing.setRegionCode(regionCode.trim().toLowerCase(Locale.ROOT));
                    }
                    existing.setTrustLevel(resolvedTrust);
                    existing.setLastHeartbeatAt(Instant.now());
                    return providerRepository.save(existing);
                })
                .orElseGet(() -> {
                    Provider created = new Provider();
                    created.setTenantId(tenantId);
                    created.setProviderKey(normalizedKey);
                    created.setName(name.trim());
                    created.setEndpoint(endpoint != null ? endpoint.trim() : null);
                    created.setRegionCode(regionCode != null ? regionCode.trim().toLowerCase(Locale.ROOT) : null);
                    created.setStatus("ACTIVE");
                    created.setTrustLevel(resolvedTrust);
                    created.setLastHeartbeatAt(Instant.now());
                    return providerRepository.save(created);
                });
    }

    @Transactional
    public String issueProviderCredential(UUID providerId, UUID callerTenantId, boolean isPlatformAdmin) {
        Provider provider = authorizeProviderAccess(providerId, callerTenantId, isPlatformAdmin);
        if (!provider.isActive()) {
            throw new AuthenticationException("Cannot issue credentials for non-active provider: " + provider.getStatus());
        }
        String rawSecret = "dgcm_prv_" + UUID.randomUUID().toString().replace("-", "") + "_" + UUID.randomUUID().toString().replace("-", "");
        provider.setCredentialHash(hashCredential(rawSecret));
        provider.setLastHeartbeatAt(Instant.now());
        providerRepository.save(provider);
        return rawSecret;
    }

    @Transactional(readOnly = true)
    public Provider verifyProviderCredential(String providerKey, String rawCredential) {
        String normalizedKey = normalizeKey(providerKey);
        if (normalizedKey == null || rawCredential == null || rawCredential.isBlank()) {
            throw new AuthenticationException("Invalid provider credentials");
        }
        Provider provider = providerRepository.findByProviderKey(normalizedKey)
                .orElseThrow(() -> new AuthenticationException("Unknown provider"));

        if (!provider.isActive() || provider.getCredentialHash() == null || provider.getCredentialHash().isBlank()) {
            throw new AuthenticationException("Provider is not authorized or has no active credential");
        }

        String candidateHash = hashCredential(rawCredential.trim());
        if (!MessageDigest.isEqual(
                provider.getCredentialHash().getBytes(StandardCharsets.UTF_8),
                candidateHash.getBytes(StandardCharsets.UTF_8)
        )) {
            throw new AuthenticationException("Invalid provider credentials");
        }

        return provider;
    }

    @Transactional
    public Provider updateStatus(UUID providerId, UUID callerTenantId, boolean isPlatformAdmin, String nextStatus) {
        Provider provider = authorizeProviderAccess(providerId, callerTenantId, isPlatformAdmin);
        if (nextStatus == null || nextStatus.isBlank()) {
            throw new IllegalArgumentException("Status must not be blank");
        }
        String normalizedStatus = nextStatus.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Unsupported provider status: " + normalizedStatus);
        }
        if ("DECOMMISSIONED".equals(provider.getStatus()) && !"DECOMMISSIONED".equals(normalizedStatus)) {
            throw new AuthenticationException("Decommissioned provider cannot transition back to " + normalizedStatus);
        }
        provider.setStatus(normalizedStatus);
        if ("ACTIVE".equals(normalizedStatus) || "DEGRADED".equals(normalizedStatus)) {
            provider.setLastHeartbeatAt(Instant.now());
        }
        return providerRepository.save(provider);
    }

    public Provider authorizeProviderAccess(UUID providerId, UUID callerTenantId, boolean isPlatformAdmin) {
        Objects.requireNonNull(providerId, "providerId is required");
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new AuthenticationException("Provider not found"));

        if (!isPlatformAdmin) {
            if (callerTenantId == null || !callerTenantId.equals(provider.getTenantId())) {
                throw new AuthenticationException("Caller tenant is not authorized for provider " + providerId);
            }
        }
        return provider;
    }

    private String normalizeKey(String key) {
        return key == null ? null : key.trim().toLowerCase(Locale.ROOT);
    }

    private String hashCredential(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 digest unavailable", ex);
        }
    }
}