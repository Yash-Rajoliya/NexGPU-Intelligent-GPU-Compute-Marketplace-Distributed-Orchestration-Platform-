package com.dgcm.identity;

import com.dgcm.identity.api.events.IdentityEventPublisher;
import com.dgcm.identity.api.model.LoginRequest;
import com.dgcm.identity.api.model.LoginResponse;
import com.dgcm.identity.application.AuthenticationService;
import com.dgcm.identity.application.TokenService;
import com.dgcm.identity.domain.Role;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.AuthenticationException;
import com.dgcm.identity.repository.UserRepository;
import com.dgcm.identity.security.JwtService;
import com.dgcm.identity.security.PasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordService passwordService;

    @Mock
    private JwtService jwtService;

    @Mock
    private IdentityEventPublisher eventPublisher;

    private TokenService tokenService;
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(86400L);
        authenticationService = new AuthenticationService(
                userRepository,
                passwordService,
                jwtService,
                tokenService,
                eventPublisher
        );
    }

    @Test
    void authenticateReturnsAccessAndRefreshTokensForValidCredentials() {
        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Role adminRole = new Role();
        adminRole.setName("ORG_ADMIN");

        User user = new User();
        user.setId(userId);
        user.setTenantId(tenantId);
        user.setEmail("user@example.com");
        user.setDisplayName("User");
        user.setPasswordHash("$2a$12$hashedpassword");
        user.setStatus("ACTIVE");
        user.setRoles(Set.of(adminRole));

        when(userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, "user@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordService.matches("password", "$2a$12$hashedpassword"))
                .thenReturn(true);
        when(jwtService.createAccessToken(eq(user), any()))
                .thenReturn("jwt-access-token");
        when(jwtService.getAccessTokenExpirationSeconds())
                .thenReturn(3600L);

        LoginResponse response = authenticationService.authenticate(
                new LoginRequest(tenantId, "USER@EXAMPLE.COM", "password")
        );

        assertEquals("jwt-access-token", response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());
        assertEquals(List.of("ORG_ADMIN"), response.roles());
        verify(eventPublisher).publishUserAuthenticated(eq(userId), eq(tenantId), any(Instant.class));
    }

    @Test
    void authenticateRejectsInvalidCredentials() {
        UUID tenantId = UUID.randomUUID();
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setTenantId(tenantId);
        user.setEmail("user@example.com");
        user.setPasswordHash("hash");
        user.setStatus("ACTIVE");

        when(userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, "user@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordService.matches("wrong", "hash"))
                .thenReturn(false);

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.authenticate(
                        new LoginRequest(tenantId, "user@example.com", "wrong")
                )
        );
    }

    @Test
    void refreshRotatesTokenAndRejectsReuse() {
        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setTenantId(tenantId);
        user.setEmail("user@example.com");
        user.setDisplayName("User");
        user.setPasswordHash("hash");
        user.setStatus("ACTIVE");

        when(userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, "user@example.com"))
                .thenReturn(Optional.of(user));
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));
        when(passwordService.matches("password", "hash"))
                .thenReturn(true);
        when(jwtService.createAccessToken(eq(user), any()))
                .thenReturn("jwt-1", "jwt-2");
        when(jwtService.getAccessTokenExpirationSeconds())
                .thenReturn(3600L);

        LoginResponse initial = authenticationService.authenticate(
                new LoginRequest(tenantId, "user@example.com", "password")
        );
        LoginResponse rotated = authenticationService.refresh(initial.refreshToken(), tenantId);

        assertEquals("jwt-2", rotated.accessToken());
        assertNotEquals(initial.refreshToken(), rotated.refreshToken());

        // Reusing the already-rotated refresh token must fail
        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.refresh(initial.refreshToken(), tenantId)
        );
    }
}