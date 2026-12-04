package com.dgcm.checkpoint.repository;

import com.dgcm.checkpoint.domain.Migration;
import com.dgcm.checkpoint.domain.MigrationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MigrationRepository extends JpaRepository<Migration, UUID> {

    Optional<Migration> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<Migration> findByTenantIdAndWorkloadIdOrderByCreatedAtDesc(
            UUID tenantId, UUID workloadId, Pageable pageable);

    Page<Migration> findByStatus(
            MigrationStatus status, Pageable pageable);
}