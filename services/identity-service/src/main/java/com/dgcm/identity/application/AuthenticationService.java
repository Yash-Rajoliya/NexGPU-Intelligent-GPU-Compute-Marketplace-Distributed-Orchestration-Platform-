package com.dgcm.identity.application;

import com.dgcm.identity.api.events.IdentityEventPublisher;
import com.dgcm.identity.api.model.LoginRequest;
import com.dgcm.identity.api.model.LoginResponse;
import com.dgcm.identity.domain.Role;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.AuthenticationException;
import com.dgcm.identity.repository.UserRepository;
import com.dgcm.identity.security.JwtService;
import com.dgcm.identity.security.PasswordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;
    private final TokenService tokenService;
    private final IdentityEventPublisher eventPublisher;

    public AuthenticationService(
            UserRepository userRepository,
            PasswordService passwordService,
            JwtService jwtService,
            TokenService tokenService,
            IdentityEventPublisher eventPublisher
    ) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.jwtService = jwtService;
        this.tokenService = tokenService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public LoginResponse authenticate(LoginRequest request) {
        Objects.requireNonNull(request, "LoginRequest must not be null");
        UUID tenantId = Objects.requireNonNull(request.tenantId(), "tenantId is required");
        String email = normalizeEmail(request.email());
        String rawPassword = request.password();

        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new AuthenticationException("Email and password must not be blank");
        }

        User user = userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, email)
                .orElseThrow(() -> new AuthenticationException("Invalid credentials"));

        if (!user.isActive() || !tenantId.equals(user.getTenantId())) {
            throw new AuthenticationException("User account is inactive or does not belong to tenant");
        }

        if (!passwordService.matches(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid credentials");
        }

        List<String> roles = user.getRoles() == null
                ? List.of()
                : user.getRoles().stream()
                        .filter(Objects::nonNull)
                        .map(Role::getName)
                        .filter(r -> r != null && !r.isBlank())
                        .distinct()
                        .toList();

        String accessToken = jwtService.createAccessToken(user, roles);
        String refreshToken = tokenService.issueRefreshToken(user);
        long expiresIn = jwtService.getAccessTokenExpirationSeconds();

        if (eventPublisher != null) {
            eventPublisher.publishUserAuthenticated(user.getId(), user.getTenantId(), Instant.now());
        }

        return new LoginResponse(
                accessToken,
                refreshToken,
                "Bearer",
                expiresIn,
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getStatus(),
                roles,
                user.getCreatedAt()
        );
    }

    @Transactional
    public LoginResponse refresh(String refreshToken, UUID expectedTenantId) {
        TokenService.RefreshTokenRecord record = tokenService.validateAndConsume(refreshToken, expectedTenantId);

        User user = userRepository.findById(record.userId())
                .orElseThrow(() -> new AuthenticationException("User not found for refresh token"));

        if (!user.isActive() || !user.getTenantId().equals(record.tenantId())) {
            tokenService.revokeAllForUser(user.getTenantId(), user.getId());
            throw new AuthenticationException("User account is inactive or tenant context invalid");
        }

        List<String> roles = user.getRoles() == null
                ? List.of()
                : user.getRoles().stream()
                        .filter(Objects::nonNull)
                        .map(Role::getName)
                        .filter(r -> r != null && !r.isBlank())
                        .distinct()
                        .toList();

        String nextAccessToken = jwtService.createAccessToken(user, roles);
        String nextRefreshToken = tokenService.rotateRefreshToken(record, user);
        long expiresIn = jwtService.getAccessTokenExpirationSeconds();

        return new LoginResponse(
                nextAccessToken,
                nextRefreshToken,
                "Bearer",
                expiresIn,
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getStatus(),
                roles,
                user.getCreatedAt()
        );
    }

    @Transactional
    public void logout(String refreshToken, UUID tenantId) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            tokenService.revokeRefreshToken(refreshToken, tenantId);
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}