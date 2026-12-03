package com.dgcm.identity.repository;

import java.util.Optional;
import java.util.UUID;

import com.dgcm.identity.domain.Tenant;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByTenantKey(String tenantKey);

    boolean existsByTenantKey(String tenantKey);
}