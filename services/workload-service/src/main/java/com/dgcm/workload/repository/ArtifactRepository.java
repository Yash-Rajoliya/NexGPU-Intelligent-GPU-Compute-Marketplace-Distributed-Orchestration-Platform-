package com.dgcm.workload.repository;

import com.dgcm.workload.domain.WorkloadArtifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArtifactRepository extends JpaRepository<WorkloadArtifact, UUID> {

    List<WorkloadArtifact> findByWorkloadIdAndTenantIdOrderByCreatedAtDesc(UUID workloadId, UUID tenantId);

    Optional<WorkloadArtifact> findByIdAndWorkloadIdAndTenantId(UUID id, UUID workloadId, UUID tenantId);

    long countByWorkloadIdAndTenantId(UUID workloadId, UUID tenantId);
}