package com.dgcm.billing.service;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.repository.BillingAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class BillingService {

    private final BillingAccountRepository accounts;
    private final LedgerService ledger;

    public BillingService(
            BillingAccountRepository accounts,
            LedgerService ledger) {
        this.accounts = accounts;
        this.ledger = ledger;
    }

    @Transactional(readOnly = true)
    public BalanceView getBalance(UUID tenantId, UUID accountId) {
        BillingAccount account = accounts.findByIdAndTenantId(
                        accountId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Billing account not found"));

        return new BalanceView(
                account.getId(), account.getCurrency(), account.getBalance());
    }

    @Transactional
    public BalanceView credit(
            UUID tenantId,
            UUID accountId,
            String idempotencyKey,
            BigDecimal amount,
            String description) {
        ledger.credit(
                tenantId, accountId, idempotencyKey, amount, description);
        return getBalance(tenantId, accountId);
    }

    public record BalanceView(
            UUID accountId,
            String currency,
            BigDecimal balance) {
    }
}