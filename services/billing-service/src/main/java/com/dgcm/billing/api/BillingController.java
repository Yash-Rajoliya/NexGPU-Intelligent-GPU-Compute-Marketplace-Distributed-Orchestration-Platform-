package com.dgcm.billing.api;

import com.dgcm.billing.domain.BillingAccount;
import com.dgcm.billing.domain.Transaction;
import com.dgcm.billing.ledger.LedgerEntry;
import com.dgcm.billing.ledger.LedgerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billing/accounts")
public class BillingController {

    public record CreditAccountRequest(
            UUID tenantId,
            String currency,
            String referenceKey,
            BigDecimal amount,
            String description
    ) {}

    private final LedgerService ledgerService;

    public BillingController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<BillingAccount> getOrCreateTenantAccount(
            @PathVariable UUID tenantId,
            @RequestParam(value = "currency", defaultValue = "USD") String currency
    ) {
        return ResponseEntity.ok(ledgerService.getOrCreateAccount(tenantId, currency));
    }

    @PostMapping("/credit")
    public ResponseEntity<Transaction> creditAccount(@RequestBody CreditAccountRequest request) {
        Transaction tx = ledgerService.creditAccount(
                request.tenantId(),
                request.currency(),
                request.referenceKey(),
                request.amount(),
                request.description()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(tx);
    }

    @GetMapping("/{accountId}/ledger")
    public ResponseEntity<List<LedgerEntry>> getLedgerEntries(@PathVariable UUID accountId) {
        return ResponseEntity.ok(ledgerService.getAccountEntries(accountId));
    }
}