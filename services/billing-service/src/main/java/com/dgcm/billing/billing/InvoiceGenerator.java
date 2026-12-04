package com.dgcm.billing.billing;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.domain.Invoice;
import com.dgcm.billing.domain.UsageRecord;
import com.dgcm.billing.events.BillingEventPublisher;
import com.dgcm.billing.ledger.LedgerService;
import com.dgcm.billing.repository.InvoiceRepository;
import com.dgcm.billing.repository.UsageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class InvoiceGenerator {

    private static final DateTimeFormatter INV_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final UsageRepository usageRepository;
    private final InvoiceRepository invoiceRepository;
    private final LedgerService ledgerService;
    private final BillingEventPublisher eventPublisher;

    public InvoiceGenerator(
            UsageRepository usageRepository,
            InvoiceRepository invoiceRepository,
            LedgerService ledgerService,
            BillingEventPublisher eventPublisher
    ) {
        this.usageRepository = usageRepository;
        this.invoiceRepository = invoiceRepository;
        this.ledgerService = ledgerService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public synchronized Invoice generateInvoice(
            UUID tenantId,
            Instant periodStart,
            Instant periodEnd,
            BigDecimal taxRate,
            String currency
    ) {
        BillingAccount account = ledgerService.getOrCreateAccount(tenantId, currency);
        Instant effectiveStart = periodStart != null ? periodStart : Instant.EPOCH;
        Instant effectiveEnd = periodEnd != null ? periodEnd : Instant.now();

        List<UsageRecord> unbilled = usageRepository
                .findByTenantIdAndBilledFalseAndWindowEndLessThanEqualOrderByWindowStartAsc(tenantId, effectiveEnd)
                .stream()
                .filter(u -> !u.getWindowEnd().isBefore(effectiveStart))
                .toList();

        BigDecimal totalGpuHours = unbilled.stream()
                .map(UsageRecord::getGpuHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(6, RoundingMode.HALF_UP);
        BigDecimal subtotal = unbilled.stream()
                .map(UsageRecord::getComputedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(6, RoundingMode.HALF_UP);

        BigDecimal effectiveTaxRate = (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0)
                ? taxRate
                : BigDecimal.ZERO;
        BigDecimal taxAmount = subtotal.multiply(effectiveTaxRate).setScale(6, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.add(taxAmount).setScale(6, RoundingMode.HALF_UP);

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-" + INV_DATE_FMT.format(Instant.now()) + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        invoice.setTenantId(tenantId);
        invoice.setAccountId(account.getId());
        invoice.setPeriodStart(effectiveStart);
        invoice.setPeriodEnd(effectiveEnd);
        invoice.setLineItemCount(unbilled.size());
        invoice.setTotalGpuHours(totalGpuHours);
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);
        invoice.setCurrency(account.getCurrency());
        invoice.setStatus(totalAmount.compareTo(BigDecimal.ZERO) == 0 ? "PAID" : "ISSUED");
        if ("PAID".equals(invoice.getStatus())) {
            invoice.setPaidAt(Instant.now());
        }

        Invoice saved = invoiceRepository.save(invoice);
        for (UsageRecord usage : unbilled) {
            if (!usage.isBilled()) {
                usage.setBilled(true);
                usage.setInvoiceId(saved.getId());
            }
        }
        usageRepository.saveAll(unbilled);

        if (eventPublisher != null) {
            eventPublisher.publishInvoiceIssued(saved);
        }
        return saved;
    }

    @Transactional
    public synchronized Invoice recalculateInvoice(UUID invoiceId, BigDecimal taxRate) {
        Invoice invoice = getInvoice(invoiceId);
        if ("PAID".equalsIgnoreCase(invoice.getStatus()) || "VOID".equalsIgnoreCase(invoice.getStatus())) {
            return invoice;
        }

        List<UsageRecord> periodRecords = usageRepository
                .findByTenantIdAndWindowStartGreaterThanEqualAndWindowEndLessThanEqualOrderByWindowStartAsc(
                        invoice.getTenantId(),
                        invoice.getPeriodStart(),
                        invoice.getPeriodEnd()
                )
                .stream()
                .filter(u -> !u.isBilled() || invoiceId.equals(u.getInvoiceId()))
                .toList();

        BigDecimal totalGpuHours = periodRecords.stream()
                .map(UsageRecord::getGpuHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(6, RoundingMode.HALF_UP);
        BigDecimal subtotal = periodRecords.stream()
                .map(UsageRecord::getComputedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(6, RoundingMode.HALF_UP);

        BigDecimal effectiveTaxRate = (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) >= 0)
                ? taxRate
                : BigDecimal.ZERO;
        BigDecimal taxAmount = subtotal.multiply(effectiveTaxRate).setScale(6, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.add(taxAmount).setScale(6, RoundingMode.HALF_UP);

        invoice.setLineItemCount(periodRecords.size());
        invoice.setTotalGpuHours(totalGpuHours);
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);

        for (UsageRecord u : periodRecords) {
            u.setBilled(true);
            u.setInvoiceId(invoice.getId());
        }
        usageRepository.saveAll(periodRecords);
        return invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public Invoice getInvoice(UUID invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new NoSuchElementException("Invoice not found: " + invoiceId));
    }

    @Transactional(readOnly = true)
    public List<Invoice> listInvoicesByTenant(UUID tenantId) {
        return invoiceRepository.findByTenantIdOrderByIssuedAtDesc(tenantId);
    }
}