package com.dgcm.scheduler.repository;

import com.dgcm.scheduler.domain.Placement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface PlacementRepository extends JpaRepository<Placement, UUID> {
    List<Placement> findByWorkloadIdOrderByCreatedAtDesc(UUID workloadId);
    List<Placement> findByTenantIdAndStatus(UUID tenantId, Placement.Status status);
    long countByClusterIdAndStatusIn(UUID clusterId, List<Placement.Status> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Placement p where p.placementId = :id")
    Optional<Placement> findByIdForUpdate(@Param("id") UUID id);
}