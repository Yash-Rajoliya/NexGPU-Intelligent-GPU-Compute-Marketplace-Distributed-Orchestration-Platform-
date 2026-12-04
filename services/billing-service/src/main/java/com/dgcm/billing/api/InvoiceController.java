package com.dgcm.billing.api;

import com.dgcm.billing.billing.BillingEngine;
import com.dgcm.billing.billing.InvoiceGenerator;
import com.dgcm.billing.domain.Invoice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billing/invoices")
public class InvoiceController {

    public record GenerateInvoiceRequest(
            UUID tenantId,
            Instant periodStart,
            Instant periodEnd,
            BigDecimal taxRate,
            String currency
    ) {}

    private final BillingEngine billingEngine;
    private final InvoiceGenerator invoiceGenerator;

    public InvoiceController(BillingEngine billingEngine, InvoiceGenerator invoiceGenerator) {
        this.billingEngine = billingEngine;
        this.invoiceGenerator = invoiceGenerator;
    }

    @PostMapping
    public ResponseEntity<Invoice> generate(@RequestBody GenerateInvoiceRequest request) {
        Invoice invoice = billingEngine.closeBillingPeriod(
                request.tenantId(),
                request.periodStart(),
                request.periodEnd(),
                request.taxRate(),
                request.currency()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(invoice);
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<Invoice> get(@PathVariable UUID invoiceId) {
        return ResponseEntity.ok(invoiceGenerator.getInvoice(invoiceId));
    }

    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<List<Invoice>> listByTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(invoiceGenerator.listInvoicesByTenant(tenantId));
    }
}