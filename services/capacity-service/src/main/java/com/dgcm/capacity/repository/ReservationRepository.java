package com.dgcm.capacity.repository;

import com.dgcm.capacity.domain.CapacityReservation;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository
        extends JpaRepository<CapacityReservation, UUID> {

    List<CapacityReservation> findAllByWorkloadId(UUID workloadId);

    List<CapacityReservation> findAllByClusterIdAndStatus(
            UUID clusterId, CapacityReservation.Status status);

    Optional<CapacityReservation> findByWorkloadIdAndStatus(
            UUID workloadId, CapacityReservation.Status status);

    List<CapacityReservation> findAllByStatusAndExpiresAtBefore(
            CapacityReservation.Status status, Instant cutoff);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from CapacityReservation r where r.id = :id")
    Optional<CapacityReservation> findByIdForUpdate(@Param("id") UUID id);
}