package com.dgcm.billing;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.ledger.LedgerEntry;
import com.dgcm.billing.ledger.LedgerRepository;
import com.dgcm.billing.ledger.LedgerService;
import com.dgcm.billing.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema="
})
class LedgerServiceTest {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private LedgerRepository ledgerRepository;

    @Test
    void postsBalancedDoubleEntryJournalsAndEnforcesBalanceChecks() {
        LedgerService ledgerService = new LedgerService(accountRepository, ledgerRepository, null);
        UUID tenantId = UUID.randomUUID();

        ledgerService.creditAccount(tenantId, "USD", "topup-100", new BigDecimal("100.00"), "Initial deposit");
        ledgerService.debitUsageCharge(tenantId, "USD", "charge-35", new BigDecimal("35.50"), "GPU run");

        BillingAccount account = ledgerService.getOrCreateAccount(tenantId, "USD");
        assertEquals(new BigDecimal("64.500000"), account.getAvailableBalance());

        List<LedgerEntry> entries = ledgerService.getAccountEntries(account.getId());
        assertEquals(4, entries.size());

        BigDecimal totalDebits = entries.stream()
                .filter(e -> "DEBIT".equals(e.getEntrySide()))
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredits = entries.stream()
                .filter(e -> "CREDIT".equals(e.getEntrySide()))
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(totalDebits, totalCredits);

        assertThrows(IllegalStateException.class, () ->
                ledgerService.debitUsageCharge(tenantId, "USD", "overdraft-1", new BigDecimal("200.00"), "Overdraft")
        );
    }
}