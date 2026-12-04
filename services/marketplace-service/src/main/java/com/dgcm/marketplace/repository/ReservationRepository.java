package com.dgcm.marketplace.repository;

import com.dgcm.marketplace.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    Optional<Reservation> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<Reservation> findByTenantIdAndIdempotencyKey(UUID tenantId, String idempotencyKey);

    Optional<Reservation> findByBidIdAndProviderIdAndStatusIn(UUID bidId, UUID providerId, Collection<String> statuses);

    List<Reservation> findByTenantIdOrderByReservedAtDesc(UUID tenantId);

    List<Reservation> findByWorkloadIdAndStatusIn(UUID workloadId, Collection<String> statuses);
}