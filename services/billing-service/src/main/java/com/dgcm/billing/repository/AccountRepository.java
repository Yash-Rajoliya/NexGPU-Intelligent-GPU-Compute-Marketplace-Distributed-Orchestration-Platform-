package com.dgcm.billing.repository;

import com.dgcm.billing.domain.BillingAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<BillingAccount, UUID> {

    Optional<BillingAccount> findByTenantIdAndCurrencyIgnoreCase(UUID tenantId, String currency);

    Optional<BillingAccount> findFirstByTenantId(UUID tenantId);
}