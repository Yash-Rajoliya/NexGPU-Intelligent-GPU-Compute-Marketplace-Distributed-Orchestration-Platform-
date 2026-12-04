package com.dgcm.billing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "invoices",
    indexes = {
        @Index(name = "idx_invoices_tenant_period", columnList = "tenant_id, period_start, period_end"),
        @Index(name = "idx_invoices_status", columnList = "status")
    }
)
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 64)
    private String invoiceNumber;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "period_start", nullable = false)
    private Instant periodStart;

    @Column(name = "period_end", nullable = false)
    private Instant periodEnd;

    @Column(name = "line_item_count", nullable = false)
    private int lineItemCount;

    @Column(name = "total_gpu_hours", nullable = false, precision = 18, scale = 6)
    private BigDecimal totalGpuHours = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);

    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal subtotal = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);

    @Column(name = "tax_amount", nullable = false, precision = 18, scale = 6)
    private BigDecimal taxAmount = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);

    @Column(name = "total_amount", nullable = false, precision = 18, scale = 6)
    private BigDecimal totalAmount = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @Column(nullable = false, length = 32)
    private String status = "ISSUED";

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    @PrePersist
    void onCreate() {
        currency = (currency == null || currency.isBlank()) ? "USD" : currency.trim().toUpperCase(Locale.ROOT);
        status = (status == null || status.isBlank()) ? "ISSUED" : status.trim().toUpperCase(Locale.ROOT);
        totalGpuHours = normalize(totalGpuHours);
        subtotal = normalize(subtotal);
        taxAmount = normalize(taxAmount);
        totalAmount = normalize(totalAmount);
        Instant now = Instant.now();
        if (issuedAt == null) {
            issuedAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        status = status.trim().toUpperCase(Locale.ROOT);
        updatedAt = Instant.now();
    }

    private BigDecimal normalize(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(6, RoundingMode.HALF_UP);
    }

    public UUID getId() {
        return id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public Instant getPeriodStart() {
        return periodStart;
    }

    public Instant getPeriodEnd() {
        return periodEnd;
    }

    public int getLineItemCount() {
        return lineItemCount;
    }

    public BigDecimal getTotalGpuHours() {
        return totalGpuHours;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }

    public void setPeriodStart(Instant periodStart) {
        this.periodStart = periodStart;
    }

    public void setPeriodEnd(Instant periodEnd) {
        this.periodEnd = periodEnd;
    }

    public void setLineItemCount(int lineItemCount) {
        this.lineItemCount = lineItemCount;
    }

    public void setTotalGpuHours(BigDecimal totalGpuHours) {
        this.totalGpuHours = normalize(totalGpuHours);
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = normalize(subtotal);
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = normalize(taxAmount);
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = normalize(totalAmount);
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public void setPaidAt(Instant paidAt) {
        this.paidAt = paidAt;
    }
}