package com.dgcm.billing.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Transaction(
        UUID transactionId,
        UUID accountId,
        UUID tenantId,
        String referenceKey,
        String transactionType,
        BigDecimal amount,
        String currency,
        String description,
        Instant occurredAt
) {}