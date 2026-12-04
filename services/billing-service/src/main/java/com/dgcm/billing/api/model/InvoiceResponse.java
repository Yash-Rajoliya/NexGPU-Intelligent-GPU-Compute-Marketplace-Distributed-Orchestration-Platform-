package com.dgcm.billing.api.model;

import com.dgcm.billing.domain.Invoice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InvoiceResponse(
        UUID id,
        UUID accountId,
        String currency,
        Instant periodStart,
        Instant periodEnd,
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal total,
        String status,
        Instant createdAt) {

    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getAccountId(),
                invoice.getCurrency(),
                invoice.getPeriodStart(),
                invoice.getPeriodEnd(),
                invoice.getSubtotal(),
                invoice.getTax(),
                invoice.getTotal(),
                invoice.getStatus().name(),
                invoice.getCreatedAt());
    }
}