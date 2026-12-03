package com.dgcm.identity.api;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.UUID;

import com.dgcm.identity.domain.User;
import com.dgcm.identity.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/api-keys")
public class ApiKeyController {

    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public ApiKeyController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<ApiKeyResponse> create(
            Authentication authentication) {

        UUID userId = UUID.fromString(authentication.getName());

        User user = userRepository.findById(userId)
            .orElseThrow();

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        String secret = HexFormat.of().formatHex(bytes);
        String prefix = secret.substring(0, 12);
        String hash = sha256(secret);

        /*
         * Persistence of API keys belongs to the API-key repository/service
         * boundary. This controller intentionally returns the generated
         * secret only once; callers must persist it through that boundary.
         */
        return ResponseEntity.ok(
            new ApiKeyResponse(
                prefix,
                secret,
                user.getId()
            )
        );
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException(
                "Unable to hash API key", exception);
        }
    }

    public record ApiKeyResponse(
        String prefix,
        String secret,
        UUID userId
    ) {}
}