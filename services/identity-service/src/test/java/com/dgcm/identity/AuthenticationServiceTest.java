package com.dgcm.identity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import com.dgcm.identity.api.events.IdentityEventPublisher;
import com.dgcm.identity.api.model.LoginRequest;
import com.dgcm.identity.api.model.LoginResponse;
import com.dgcm.identity.api.security.JwtTokenService;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.AuthenticationException;
import com.dgcm.identity.repository.UserRepository;
import com.dgcm.identity.service.AuthService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenService jwtTokenService;

    @Mock
    private IdentityEventPublisher eventPublisher;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
            userRepository,
            passwordEncoder,
            jwtTokenService,
            eventPublisher
        );
    }

    @Test
    void authenticateReturnsAccessTokenForValidCredentials() {
        UUID tenantId = UUID.randomUUID();
        User user = mock(User.class);

        when(userRepository.findByTenantIdAndEmailIgnoreCase(
            tenantId,
            "user@example.com"))
            .thenReturn(Optional.of(user));

        when(user.isActive()).thenReturn(true);
        when(user.getPasswordHash()).thenReturn("hash");
        when(passwordEncoder.matches("password", "hash"))
            .thenReturn(true);
        when(user.getRoles()).thenReturn(java.util.Set.of());
        when(jwtTokenService.createToken(user, java.util.List.of()))
            .thenReturn("jwt");
        when(jwtTokenService.getExpirationSeconds())
            .thenReturn(3600L);

        when(user.getId()).thenReturn(UUID.randomUUID());
        when(user.getTenantId()).thenReturn(tenantId);
        when(user.getEmail()).thenReturn("user@example.com");
        when(user.getDisplayName()).thenReturn("User");
        when(user.getStatus()).thenReturn("ACTIVE");
        when(user.getCreatedAt()).thenReturn(java.time.Instant.now());

        LoginResponse response = authService.authenticate(
            new LoginRequest(
                tenantId,
                "user@example.com",
                "password"));

        assertEquals("jwt", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());
    }

    @Test
    void authenticateRejectsInvalidCredentials() {
        UUID tenantId = UUID.randomUUID();
        User user = mock(User.class);

        when(userRepository.findByTenantIdAndEmailIgnoreCase(
            tenantId,
            "user@example.com"))
            .thenReturn(Optional.of(user));

        when(user.isActive()).thenReturn(true);
        when(user.getPasswordHash()).thenReturn("hash");
        when(passwordEncoder.matches("wrong", "hash"))
            .thenReturn(false);

        assertThrows(
            AuthenticationException.class,
            () -> authService.authenticate(
                new LoginRequest(
                    tenantId,
                    "user@example.com",
                    "wrong")));
    }
}