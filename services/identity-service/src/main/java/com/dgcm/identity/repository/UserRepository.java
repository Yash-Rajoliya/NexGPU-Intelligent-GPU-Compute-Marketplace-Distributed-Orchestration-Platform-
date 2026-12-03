package com.dgcm.identity.repository;

import java.util.Optional;
import java.util.UUID;

import com.dgcm.identity.domain.User;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByTenantIdAndEmailIgnoreCase(
        UUID tenantId,
        String email
    );

    Optional<User> findByTenantIdAndExternalSubject(
        UUID tenantId,
        String externalSubject
    );

    boolean existsByTenantIdAndEmailIgnoreCase(
        UUID tenantId,
        String email
    );
}