package com.dgcm.checkpoint.repository;

import com.dgcm.checkpoint.domain.Checkpoint;
import com.dgcm.checkpoint.domain.CheckpointStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CheckpointRepository extends JpaRepository<Checkpoint, UUID> {

    Optional<Checkpoint> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<Checkpoint> findByTenantIdAndWorkloadIdOrderByCreatedAtDesc(
            UUID tenantId, UUID workloadId, Pageable pageable);

    long countByTenantIdAndStatus(UUID tenantId, CheckpointStatus status);
}