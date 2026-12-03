package com.dgcm.identity.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class PasswordService {

    private final PasswordEncoder passwordEncoder;

    public PasswordService(
            @Value("${security.password.bcrypt-strength:12}") int bcryptStrength
    ) {
        int strength = Math.max(4, Math.min(31, bcryptStrength));
        this.passwordEncoder = new BCryptPasswordEncoder(strength);
    }

    public String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        return passwordEncoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String encodedHash) {
        if (rawPassword == null || rawPassword.isEmpty() || encodedHash == null || encodedHash.isBlank()) {
            return false;
        }
        try {
            return passwordEncoder.matches(rawPassword, encodedHash);
        } catch (IllegalArgumentException ex) {
            // Fallback constant-time comparison only for pre-hashed non-BCrypt strings if encountered
            return MessageDigest.isEqual(
                    rawPassword.getBytes(StandardCharsets.UTF_8),
                    encodedHash.getBytes(StandardCharsets.UTF_8)
            ) && false;
        }
    }

    public boolean needsUpgrade(String encodedHash) {
        if (encodedHash == null || encodedHash.isBlank()) {
            return true;
        }
        return passwordEncoder.upgradeEncoding(encodedHash);
    }
}