package com.dgcm.billing.ledger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LedgerRepository extends JpaRepository<LedgerEntry, UUID> {

    List<LedgerEntry> findByAccountIdOrderByCreatedAtDescLegIndexAsc(UUID accountId);

    List<LedgerEntry> findByJournalIdOrderByLegIndexAsc(UUID journalId);

    List<LedgerEntry> findByTenantIdAndReferenceKeyOrderByLegIndexAsc(UUID tenantId, String referenceKey);

    boolean existsByTenantIdAndReferenceKey(UUID tenantId, String referenceKey);
}