package com.dgcm.billing.service;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.domain.Invoice;
import com.dgcm.billing.domain.UsageRecord;
import com.dgcm.billing.repository.BillingAccountRepository;
import com.dgcm.billing.repository.InvoiceRepository;
import com.dgcm.billing.repository.UsageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Service
public class InvoiceService {

    private static final BigDecimal DEFAULT_TAX_RATE =
            new BigDecimal("0.00");

    private final BillingAccountRepository accounts;
    private final InvoiceRepository invoices;
    private final UsageRepository usage;

    public InvoiceService(
            BillingAccountRepository accounts,
            InvoiceRepository invoices,
            UsageRepository usage) {
        this.accounts = accounts;
        this.invoices = invoices;
        this.usage = usage;
    }

    @Transactional
    public Invoice create(
            UUID tenantId,
            UUID accountId,
            Instant from,
            Instant to) {
        if (from == null || to == null || !from.isBefore(to)) {
            throw new IllegalArgumentException("Invalid invoice period");
        }

        if (invoices.existsByTenantIdAndAccountIdAndPeriodStartAndPeriodEnd(
                tenantId, accountId, from, to)) {
            throw new IllegalStateException(
                    "An invoice already exists for this period");
        }

        BillingAccount account = accounts.findByIdAndTenantId(
                        accountId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Billing account not found"));

        BigDecimal subtotal = usage.findOverlappingPeriod(
                        tenantId, accountId, from, to)
                .stream()
                // Only fully contained usage is charged in this baseline.
                // Implement explicit proration before production billing.
                .filter(record -> !record.getStartedAt().isBefore(from)
                        && !record.getEndedAt().isAfter(to))
                .map(UsageRecord::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(4, RoundingMode.HALF_UP);

        BigDecimal tax = subtotal.multiply(DEFAULT_TAX_RATE)
                .setScale(4, RoundingMode.HALF_UP);

        return invoices.save(Invoice.create(
                tenantId, accountId, from, to,
                account.getCurrency(), subtotal, tax));
    }

    @Transactional(readOnly = true)
    public Invoice getRequired(UUID tenantId, UUID invoiceId) {
        return invoices.findByIdAndTenantId(invoiceId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invoice not found: " + invoiceId));
    }

    @Transactional(readOnly = true)
    public Page<Invoice> list(
            UUID tenantId, UUID accountId, Pageable pageable) {
        if (!accounts.findByIdAndTenantId(accountId, tenantId).isPresent()) {
            throw new IllegalArgumentException("Billing account not found");
        }
        return invoices.findByTenantIdAndAccountIdOrderByCreatedAtDesc(
                tenantId, accountId, pageable);
    }
}