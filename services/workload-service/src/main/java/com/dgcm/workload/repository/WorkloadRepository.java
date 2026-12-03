package com.dgcm.workload.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.dgcm.workload.domain.Workload;
import com.dgcm.workload.domain.WorkloadStatus;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkloadRepository
        extends JpaRepository<Workload, UUID> {

    Optional<Workload> findByIdAndTenantId(
        UUID workloadId,
        UUID tenantId
    );

    List<Workload> findByTenantIdOrderBySubmittedAtDesc(
        UUID tenantId,
        Pageable pageable
    );

    List<Workload> findByTenantIdAndStatusOrderBySubmittedAtDesc(
        UUID tenantId,
        WorkloadStatus status,
        Pageable pageable
    );

    long countByTenantIdAndStatus(
        UUID tenantId,
        WorkloadStatus status
    );
}