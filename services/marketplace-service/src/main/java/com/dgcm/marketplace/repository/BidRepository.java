package com.dgcm.marketplace.repository;

import com.dgcm.marketplace.domain.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BidRepository extends JpaRepository<Bid, UUID> {

    Optional<Bid> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<Bid> findByTenantIdAndIdempotencyKey(UUID tenantId, String idempotencyKey);

    List<Bid> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    List<Bid> findByGpuModelIgnoreCaseAndStatusInOrderByMaximumPricePerGpuHourDescCreatedAtAsc(
            String gpuModel,
            Collection<String> statuses
    );
}