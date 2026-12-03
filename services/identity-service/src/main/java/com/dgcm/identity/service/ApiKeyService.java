package com.dgcm.identity.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.UUID;

import com.dgcm.identity.api.events.IdentityEventPublisher;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.UserNotFoundException;
import com.dgcm.identity.repository.UserRepository;

import org.springframework.stereotype.Service;

@Service
public class ApiKeyService {

    private static final int KEY_BYTES = 32;

    private final UserRepository userRepository;
    private final IdentityEventPublisher eventPublisher;
    private final SecureRandom secureRandom;

    public ApiKeyService(
            UserRepository userRepository,
            IdentityEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
        this.secureRandom = new SecureRandom();
    }

    public GeneratedApiKey generate(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() ->
                new UserNotFoundException(userId));

        byte[] bytes = new byte[KEY_BYTES];
        secureRandom.nextBytes(bytes);

        String secret =
            HexFormat.of().formatHex(bytes);

        String prefix =
            secret.substring(0, 12);

        String hash = sha256(secret);

        /*
         * The API-key database repository is intentionally not invented
         * because it is not part of the supplied Batch 06 file list.
         * The hash is returned to the application boundary for persistence.
         */
        eventPublisher.publishApiKeyCreated(
            user.getTenantId(),
            user.getId(),
            prefix);

        return new GeneratedApiKey(
            prefix,
            secret,
            hash,
            user.getId(),
            user.getTenantId()
        );
    }

    public boolean matches(
            String suppliedSecret,
            String storedHash) {

        if (suppliedSecret == null ||
            storedHash == null) {
            return false;
        }

        return MessageDigest.isEqual(
            sha256(suppliedSecret)
                .getBytes(StandardCharsets.UTF_8),
            storedHash.getBytes(StandardCharsets.UTF_8));
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                    .digest(
                        value.getBytes(
                            StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException(
                "Unable to hash API key",
                exception);
        }
    }

    public record GeneratedApiKey(
        String prefix,
        String secret,
        String hash,
        UUID userId,
        UUID tenantId
    ) {}
}