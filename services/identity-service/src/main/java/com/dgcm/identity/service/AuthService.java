package com.dgcm.identity.service;

import java.util.List;
import java.util.UUID;

import com.dgcm.identity.api.events.IdentityEventPublisher;
import com.dgcm.identity.api.model.LoginRequest;
import com.dgcm.identity.api.model.LoginResponse;
import com.dgcm.identity.api.model.UserResponse;
import com.dgcm.identity.api.security.JwtTokenService;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.AuthenticationException;
import com.dgcm.identity.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final IdentityEventPublisher eventPublisher;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            IdentityEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.eventPublisher = eventPublisher;
    }

    public LoginResponse authenticate(LoginRequest request) {
        User user = userRepository
            .findByTenantIdAndEmailIgnoreCase(
                request.tenantId(),
                request.email())
            .orElseThrow(() ->
                new AuthenticationException(
                    "Invalid credentials"));

        if (!user.isActive() ||
            !passwordEncoder.matches(
                request.password(),
                user.getPasswordHash())) {
            throw new AuthenticationException(
                "Invalid credentials");
        }

        List<String> roles = user.getRoles()
            .stream()
            .map(role -> role.getName())
            .toList();

        String accessToken =
            jwtTokenService.createToken(user, roles);

        return new LoginResponse(
            accessToken,
            "Bearer",
            jwtTokenService.getExpirationSeconds(),
            UserResponse.from(user)
        );
    }

    public boolean validatePassword(
            User user,
            String password) {

        return user.isActive() &&
            passwordEncoder.matches(
                password,
                user.getPasswordHash());
    }

    public UUID resolveUserId(String token) {
        return jwtTokenService.parse(token)
            .map(JwtTokenService.TokenClaims::userId)
            .orElseThrow(() ->
                new AuthenticationException(
                    "Invalid or expired token"));
    }
}