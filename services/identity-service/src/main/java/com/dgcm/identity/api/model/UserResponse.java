package com.dgcm.identity.api.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.dgcm.identity.domain.User;

public record UserResponse(
    UUID id,
    UUID tenantId,
    String email,
    String displayName,
    String status,
    List<String> roles,
    Instant createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getTenantId(),
            user.getEmail(),
            user.getDisplayName(),
            user.getStatus(),
            user.getRoles()
                .stream()
                .map(role -> role.getName())
                .toList(),
            user.getCreatedAt()
        );
    }
}