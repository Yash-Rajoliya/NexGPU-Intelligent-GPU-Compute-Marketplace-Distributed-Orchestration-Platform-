package com.dgcm.billing.repository;

import com.dgcm.billing.domain.UsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsageRepository extends JpaRepository<UsageRecord, UUID> {

    Optional<UsageRecord> findByIdempotencyKey(String idempotencyKey);

    List<UsageRecord> findByTenantIdAndWindowStartGreaterThanEqualAndWindowEndLessThanEqualOrderByWindowStartAsc(
            UUID tenantId,
            Instant windowStart,
            Instant windowEnd
    );

    List<UsageRecord> findByTenantIdAndBilledFalseAndWindowEndLessThanEqualOrderByWindowStartAsc(
            UUID tenantId,
            Instant periodEnd
    );

    List<UsageRecord> findByWorkloadIdOrderByWindowStartAsc(UUID workloadId);
}