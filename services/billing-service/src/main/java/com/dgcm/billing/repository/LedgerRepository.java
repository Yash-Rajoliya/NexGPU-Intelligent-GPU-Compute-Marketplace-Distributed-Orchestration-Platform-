package com.dgcm.billing.repository;

import com.dgcm.billing.domain.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LedgerRepository extends JpaRepository<LedgerEntry, UUID> {

    Optional<LedgerEntry> findByTenantIdAndIdempotencyKey(
            UUID tenantId, String idempotencyKey);

    Page<LedgerEntry> findByTenantIdAndAccountIdOrderByCreatedAtDesc(
            UUID tenantId, UUID accountId, Pageable pageable);
}