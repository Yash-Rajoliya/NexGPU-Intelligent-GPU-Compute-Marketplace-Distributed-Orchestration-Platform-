package com.dgcm.billing.billing;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.domain.Invoice;
import com.dgcm.billing.domain.Transaction;
import com.dgcm.billing.domain.UsageRecord;
import com.dgcm.billing.ledger.LedgerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class BillingEngine {

    public record MeterAndSettleResult(
            UsageRecord usageRecord,
            Transaction ledgerTransaction,
            BillingAccount updatedAccount
    ) {}

    private final UsageMeter usageMeter;
    private final LedgerService ledgerService;
    private final InvoiceGenerator invoiceGenerator;

    public BillingEngine(
            UsageMeter usageMeter,
            LedgerService ledgerService,
            InvoiceGenerator invoiceGenerator
    ) {
        this.usageMeter = usageMeter;
        this.ledgerService = ledgerService;
        this.invoiceGenerator = invoiceGenerator;
    }

    @Transactional
    public MeterAndSettleResult meterAndSettleUsage(UsageMeter.MeterUsageCommand command) {
        UsageRecord usage = usageMeter.recordUsage(command);
        String chargeRef = "usage:" + usage.getIdempotencyKey();

        Transaction tx = null;
        if (usage.getComputedCost().compareTo(BigDecimal.ZERO) > 0) {
            // debitUsageCharge is idempotent on (tenantId, chargeRef) across event replays
            tx = ledgerService.debitUsageCharge(
                    usage.getTenantId(),
                    usage.getCurrency(),
                    chargeRef,
                    usage.getComputedCost(),
                    "GPU usage charge for workload " + usage.getWorkloadId()
                            + " (" + usage.getGpuCount() + "x " + usage.getGpuModel() + ")"
            );
        }
        BillingAccount account = ledgerService.getOrCreateAccount(usage.getTenantId(), usage.getCurrency());
        return new MeterAndSettleResult(usage, tx, account);
    }

    @Transactional
    public Invoice closeBillingPeriod(
            UUID tenantId,
            Instant periodStart,
            Instant periodEnd,
            BigDecimal taxRate,
            String currency
    ) {
        return invoiceGenerator.generateInvoice(tenantId, periodStart, periodEnd, taxRate, currency);
    }
}