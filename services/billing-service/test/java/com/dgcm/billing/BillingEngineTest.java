package com.dgcm.billing;

import com.dgcm.billing.billing.BillingEngine;
import com.dgcm.billing.billing.CostCalculator;
import com.dgcm.billing.billing.InvoiceGenerator;
import com.dgcm.billing.billing.UsageMeter;
import com.dgcm.billing.domain.Invoice;
import com.dgcm.billing.ledger.LedgerRepository;
import com.dgcm.billing.ledger.LedgerService;
import com.dgcm.billing.repository.AccountRepository;
import com.dgcm.billing.repository.InvoiceRepository;
import com.dgcm.billing.repository.UsageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema="
})
class BillingEngineTest {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private LedgerRepository ledgerRepository;

    @Autowired
    private UsageRepository usageRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Test
    void preventsDuplicateBillingOnEventReplayAndSupportsInvoiceRecalculation() {
        LedgerService ledgerService = new LedgerService(accountRepository, ledgerRepository, null);
        UsageMeter usageMeter = new UsageMeter(usageRepository, new CostCalculator(), null);
        InvoiceGenerator invoiceGenerator = new InvoiceGenerator(usageRepository, invoiceRepository, ledgerService, null);
        BillingEngine engine = new BillingEngine(usageMeter, ledgerService, invoiceGenerator);

        UUID tenantId = UUID.randomUUID();
        ledgerService.creditAccount(tenantId, "USD", "deposit-1", new BigDecimal("500.00"), "Top-up");

        Instant t0 = Instant.parse("2026-12-01T00:00:00Z");
        Instant t1 = Instant.parse("2026-12-01T02:00:00Z");

        UsageMeter.MeterUsageCommand cmd = new UsageMeter.MeterUsageCommand(
                "usage-replay-001",
                tenantId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "A100-80GB",
                2,
                t0,
                t1,
                "ON_DEMAND",
                new BigDecimal("2.00"),
                "USD"
        );

        BillingEngine.MeterAndSettleResult first = engine.meterAndSettleUsage(cmd);
        BillingEngine.MeterAndSettleResult replay = engine.meterAndSettleUsage(cmd);

        assertEquals(new BigDecimal("8.000000"), first.usageRecord().getComputedCost());
        assertEquals(new BigDecimal("492.000000"), first.updatedAccount().getAvailableBalance());
        // Replay must not double-charge
        assertEquals(new BigDecimal("492.000000"), replay.updatedAccount().getAvailableBalance());
        assertEquals(first.ledgerTransaction().transactionId(), replay.ledgerTransaction().transactionId());

        Invoice invoice = engine.closeBillingPeriod(tenantId, t0, t1, new BigDecimal("0.10"), "USD");
        assertEquals(1, invoice.getLineItemCount());
        assertEquals(new BigDecimal("8.800000"), invoice.getTotalAmount());

        Invoice recalculated = invoiceGenerator.recalculateInvoice(invoice.getId(), new BigDecimal("0.15"));
        assertEquals(new BigDecimal("9.200000"), recalculated.getTotalAmount());
    }
}