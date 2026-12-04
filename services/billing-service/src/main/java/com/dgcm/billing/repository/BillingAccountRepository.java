package com.dgcm.billing.repository;

import com.dgcm.billing.domain.BillingAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface BillingAccountRepository
        extends JpaRepository<BillingAccount, UUID> {

    Optional<BillingAccount> findByIdAndTenantId(
            UUID id, UUID tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select account from BillingAccount account
        where account.id = :accountId and account.tenantId = :tenantId
        """)
    Optional<BillingAccount> findForUpdate(
            @Param("tenantId") UUID tenantId,
            @Param("accountId") UUID accountId);
}