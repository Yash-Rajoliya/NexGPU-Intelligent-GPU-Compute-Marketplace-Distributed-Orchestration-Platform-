package com.dgcm.billing.service;

import com.dgcm.billing.api.model.UsageResponse;
import com.dgcm.billing.repository.BillingAccountRepository;
import com.dgcm.billing.repository.UsageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class UsageService {

    private final BillingAccountRepository accounts;
    private final UsageRepository usage;

    public UsageService(
            BillingAccountRepository accounts,
            UsageRepository usage) {
        this.accounts = accounts;
        this.usage = usage;
    }

    @Transactional(readOnly = true)
    public Page<UsageResponse> list(
            UUID tenantId,
            UUID accountId,
            Instant from,
            Instant to,
            Pageable pageable) {
        if (from == null || to == null || !from.isBefore(to)) {
            throw new IllegalArgumentException("Invalid usage period");
        }

        accounts.findByIdAndTenantId(accountId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Billing account not found"));

        return usage.findOverlappingPeriod(
                        tenantId, accountId, from, to, pageable)
                .map(UsageResponse::from);
    }
}