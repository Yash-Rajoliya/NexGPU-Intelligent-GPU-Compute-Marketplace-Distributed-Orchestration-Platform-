package com.dgcm.billing.ledger;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.domain.Transaction;
import com.dgcm.billing.events.BillingEventPublisher;
import com.dgcm.billing.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class LedgerService {

    private final AccountRepository accountRepository;
    private final LedgerRepository ledgerRepository;
    private final BillingEventPublisher eventPublisher;

    public LedgerService(
            AccountRepository accountRepository,
            LedgerRepository ledgerRepository,
            BillingEventPublisher eventPublisher
    ) {
        this.accountRepository = accountRepository;
        this.ledgerRepository = ledgerRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public BillingAccount getOrCreateAccount(UUID tenantId, String currency) {
        Objects.requireNonNull(tenantId, "tenantId is required");
        String normCurrency = (currency == null || currency.isBlank()) ? "USD" : currency.trim().toUpperCase();
        return accountRepository.findByTenantIdAndCurrencyIgnoreCase(tenantId, normCurrency)
                .orElseGet(() -> {
                    BillingAccount account = new BillingAccount();
                    account.setTenantId(tenantId);
                    account.setCurrency(normCurrency);
                    account.setAvailableBalance(BigDecimal.ZERO);
                    account.setReservedBalance(BigDecimal.ZERO);
                    account.setCreditLimit(BigDecimal.ZERO);
                    account.setStatus("ACTIVE");
                    return accountRepository.save(account);
                });
    }

    @Transactional
    public synchronized Transaction creditAccount(
            UUID tenantId,
            String currency,
            String referenceKey,
            BigDecimal amount,
            String description
    ) {
        BigDecimal normalizedAmount = validatePositiveAmount(amount);
        BillingAccount account = getOrCreateAccount(tenantId, currency);
        String ref = normalizeRef(referenceKey);

        if (ledgerRepository.existsByTenantIdAndReferenceKey(tenantId, ref)) {
            List<LedgerEntry> existing = ledgerRepository.findByTenantIdAndReferenceKeyOrderByLegIndexAsc(tenantId, ref);
            LedgerEntry primary = existing.get(0);
            return new Transaction(
                    primary.getJournalId(),
                    account.getId(),
                    tenantId,
                    ref,
                    "CREDIT_TOPUP",
                    primary.getAmount(),
                    account.getCurrency(),
                    primary.getDescription(),
                    primary.getCreatedAt()
            );
        }

        BigDecimal newBalance = account.getAvailableBalance().add(normalizedAmount).setScale(6, RoundingMode.HALF_UP);
        account.setAvailableBalance(newBalance);
        accountRepository.save(account);

        UUID journalId = UUID.randomUUID();
        // Double-entry: Debit Cash/Clearing (1010), Credit Customer Prepayment Liability (2010)
        LedgerEntry debitCash = buildEntry(
                journalId, 0, account.getId(), tenantId, ref,
                "1010-CASH-CLEARING", "DEBIT", normalizedAmount, account.getCurrency(), newBalance, description
        );
        LedgerEntry creditLiability = buildEntry(
                journalId, 1, account.getId(), tenantId, ref,
                "2010-CUSTOMER-PREPAYMENT", "CREDIT", normalizedAmount, account.getCurrency(), newBalance, description
        );
        ledgerRepository.saveAll(List.of(debitCash, creditLiability));

        Transaction tx = new Transaction(
                journalId,
                account.getId(),
                tenantId,
                ref,
                "CREDIT_TOPUP",
                normalizedAmount,
                account.getCurrency(),
                description,
                Instant.now()
        );
        if (eventPublisher != null) {
            eventPublisher.publishLedgerPosted(tx);
        }
        return tx;
    }

    @Transactional
    public synchronized Transaction debitUsageCharge(
            UUID tenantId,
            String currency,
            String referenceKey,
            BigDecimal amount,
            String description
    ) {
        BigDecimal normalizedAmount = validatePositiveAmount(amount);
        BillingAccount account = getOrCreateAccount(tenantId, currency);
        String ref = normalizeRef(referenceKey);

        if (ledgerRepository.existsByTenantIdAndReferenceKey(tenantId, ref)) {
            List<LedgerEntry> existing = ledgerRepository.findByTenantIdAndReferenceKeyOrderByLegIndexAsc(tenantId, ref);
            LedgerEntry primary = existing.get(0);
            return new Transaction(
                    primary.getJournalId(),
                    account.getId(),
                    tenantId,
                    ref,
                    "USAGE_CHARGE",
                    primary.getAmount(),
                    account.getCurrency(),
                    primary.getDescription(),
                    primary.getCreatedAt()
            );
        }

        if (account.effectivePurchasingPower().compareTo(normalizedAmount) < 0) {
            throw new IllegalStateException("Insufficient funds/credit limit on account=" + account.getId());
        }

        BigDecimal newBalance = account.getAvailableBalance().subtract(normalizedAmount).setScale(6, RoundingMode.HALF_UP);
        account.setAvailableBalance(newBalance);
        accountRepository.save(account);

        UUID journalId = UUID.randomUUID();
        // Double-entry: Debit Customer Prepayment Liability (2010), Credit Compute Revenue (4010)
        LedgerEntry debitLiability = buildEntry(
                journalId, 0, account.getId(), tenantId, ref,
                "2010-CUSTOMER-PREPAYMENT", "DEBIT", normalizedAmount, account.getCurrency(), newBalance, description
        );
        LedgerEntry creditRevenue = buildEntry(
                journalId, 1, account.getId(), tenantId, ref,
                "4010-GPU-COMPUTE-REVENUE", "CREDIT", normalizedAmount, account.getCurrency(), newBalance, description
        );
        ledgerRepository.saveAll(List.of(debitLiability, creditRevenue));

        Transaction tx = new Transaction(
                journalId,
                account.getId(),
                tenantId,
                ref,
                "USAGE_CHARGE",
                normalizedAmount,
                account.getCurrency(),
                description,
                Instant.now()
        );
        if (eventPublisher != null) {
            eventPublisher.publishLedgerPosted(tx);
        }
        return tx;
    }

    @Transactional(readOnly = true)
    public BigDecimal reconcileLedgerBalance(UUID accountId) {
        BillingAccount account = getAccount(accountId);
        List<LedgerEntry> entries = ledgerRepository.findByAccountIdOrderByCreatedAtDescLegIndexAsc(accountId);
        BigDecimal net = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);
        for (LedgerEntry entry : entries) {
            if ("1010-CASH-CLEARING".equals(entry.getLedgerAccountCode()) && "DEBIT".equals(entry.getEntrySide())) {
                net = net.add(entry.getAmount());
            } else if ("2010-CUSTOMER-PREPAYMENT".equals(entry.getLedgerAccountCode()) && "DEBIT".equals(entry.getEntrySide())) {
                net = net.subtract(entry.getAmount());
            }
        }
        return net.setScale(6, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<LedgerEntry> getAccountEntries(UUID accountId) {
        return ledgerRepository.findByAccountIdOrderByCreatedAtDescLegIndexAsc(accountId);
    }

    @Transactional(readOnly = true)
    public BillingAccount getAccount(UUID accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new NoSuchElementException("Billing account not found: " + accountId));
    }

    private LedgerEntry buildEntry(
            UUID journalId,
            int legIndex,
            UUID accountId,
            UUID tenantId,
            String referenceKey,
            String accountCode,
            String side,
            BigDecimal amount,
            String currency,
            BigDecimal balanceAfter,
            String description
    ) {
        LedgerEntry entry = new LedgerEntry();
        entry.setJournalId(journalId);
        entry.setLegIndex(legIndex);
        entry.setAccountId(accountId);
        entry.setTenantId(tenantId);
        entry.setReferenceKey(referenceKey);
        entry.setLedgerAccountCode(accountCode);
        entry.setEntrySide(side);
        entry.setAmount(amount);
        entry.setCurrency(currency);
        entry.setBalanceAfter(balanceAfter);
        entry.setDescription(description);
        return entry;
    }

    private BigDecimal validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        return amount.setScale(6, RoundingMode.HALF_UP);
    }

    private String normalizeRef(String referenceKey) {
        if (referenceKey == null || referenceKey.isBlank()) {
            return "ref-" + UUID.randomUUID();
        }
        return referenceKey.trim();
    }
}