package com.dgcm.identity.api;

import com.dgcm.identity.api.model.LoginRequest;
import com.dgcm.identity.api.model.LoginResponse;
import com.dgcm.identity.api.model.UserResponse;
import com.dgcm.identity.api.security.JwtTokenService;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.repository.UserRepository;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepository
            .findByTenantIdAndEmailIgnoreCase(
                request.tenantId(),
                request.email())
            .orElse(null);

        if (user == null ||
            !user.isActive() ||
            !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(java.util.Map.of(
                    "error", "invalid_credentials",
                    "message", "Invalid credentials"
                ));
        }

        List<String> roles = user.getRoles()
            .stream()
            .map(role -> role.getName())
            .toList();

        String token = jwtTokenService.createToken(user, roles);

        return ResponseEntity.ok(
            new LoginResponse(
                token,
                "Bearer",
                jwtTokenService.getExpirationSeconds(),
                UserResponse.from(user)
            )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}