package com.dgcm.identity.service;

import java.util.UUID;

import com.dgcm.identity.api.events.IdentityEventPublisher;
import com.dgcm.identity.api.model.UserResponse;
import com.dgcm.identity.domain.User;
import com.dgcm.identity.exception.UserNotFoundException;
import com.dgcm.identity.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final IdentityEventPublisher eventPublisher;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            IdentityEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public User getUser(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() ->
                new UserNotFoundException(userId));
    }

    @Transactional(readOnly = true)
    public UserResponse getUserResponse(UUID userId) {
        return UserResponse.from(getUser(userId));
    }

    @Transactional
    public void deactivate(UUID userId) {
        User user = getUser(userId);

        user.setStatus("INACTIVE");
        userRepository.save(user);

        eventPublisher.publishUserUpdated(
            user.getTenantId(),
            user.getId());
    }

    @Transactional
    public void activate(UUID userId) {
        User user = getUser(userId);

        user.setStatus("ACTIVE");
        userRepository.save(user);

        eventPublisher.publishUserUpdated(
            user.getTenantId(),
            user.getId());
    }

    @Transactional
    public void changePassword(
            UUID userId,
            String rawPassword) {

        if (rawPassword == null ||
            rawPassword.length() < 12) {
            throw new IllegalArgumentException(
                "Password must contain at least 12 characters");
        }

        User user = getUser(userId);

        user.setPasswordHash(
            passwordEncoder.encode(rawPassword));

        userRepository.save(user);

        eventPublisher.publishUserUpdated(
            user.getTenantId(),
            user.getId());
    }
}