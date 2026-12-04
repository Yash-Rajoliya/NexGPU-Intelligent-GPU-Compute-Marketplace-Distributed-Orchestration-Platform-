package com.dgcm.billing.service;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.domain.LedgerEntry;
import com.dgcm.billing.repository.BillingAccountRepository;
import com.dgcm.billing.repository.LedgerRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class LedgerService {

    private final BillingAccountRepository accounts;
    private final LedgerRepository ledger;

    public LedgerService(
            BillingAccountRepository accounts,
            LedgerRepository ledger) {
        this.accounts = accounts;
        this.ledger = ledger;
    }

    @Transactional
    public LedgerEntry credit(
            UUID tenantId,
            UUID accountId,
            String idempotencyKey,
            BigDecimal amount,
            String description) {
        var existing = ledger.findByTenantIdAndIdempotencyKey(
                tenantId, idempotencyKey);

        if (existing.isPresent()) {
            validateSameRequest(existing.get(), accountId, amount, "CREDIT");
            return existing.get();
        }

        BillingAccount account = accounts.findForUpdate(tenantId, accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Billing account not found"));

        LedgerEntry entry = LedgerEntry.create(
                tenantId, accountId, "CREDIT", amount,
                account.getCurrency(), idempotencyKey, description);

        account.credit(amount);
        accounts.save(account);

        // A uniqueness conflict must roll back the account update as well.
        // Let the transaction fail; a retry can read the committed entry.
        return ledger.saveAndFlush(entry);
    }

    @Transactional
    public LedgerEntry debit(
            UUID tenantId,
            UUID accountId,
            String idempotencyKey,
            BigDecimal amount,
            String description) {
        var existing = ledger.findByTenantIdAndIdempotencyKey(
                tenantId, idempotencyKey);

        if (existing.isPresent()) {
            validateSameRequest(existing.get(), accountId, amount, "DEBIT");
            return existing.get();
        }

        BillingAccount account = accounts.findForUpdate(tenantId, accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Billing account not found"));

        LedgerEntry entry = LedgerEntry.create(
                tenantId, accountId, "DEBIT", amount,
                account.getCurrency(), idempotencyKey, description);

        account.debit(amount);
        accounts.save(account);
        return ledger.saveAndFlush(entry);
    }

    private void validateSameRequest(
            LedgerEntry existing,
            UUID accountId,
            BigDecimal amount,
            String type) {
        if (!existing.getAccountId().equals(accountId)
                || existing.getAmount().compareTo(amount) != 0
                || !existing.getType().equals(type)) {
            throw new IllegalArgumentException(
                    "Idempotency key was already used for a different request");
        }
    }
}