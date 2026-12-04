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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "billing_accounts",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_billing_accounts_tenant_currency", columnNames = {"tenant_id", "currency"})
    },
    indexes = {
        @Index(name = "idx_billing_accounts_tenant_id", columnList = "tenant_id")
    }
)
public class BillingAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @Column(name = "available_balance", nullable = false, precision = 18, scale = 6)
    private BigDecimal availableBalance = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);

    @Column(name = "reserved_balance", nullable = false, precision = 18, scale = 6)
    private BigDecimal reservedBalance = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);

    @Column(name = "credit_limit", nullable = false, precision = 18, scale = 6)
    private BigDecimal creditLimit = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);

    @Column(nullable = false, length = 32)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    @PrePersist
    void onCreate() {
        currency = (currency == null || currency.isBlank()) ? "USD" : currency.trim().toUpperCase(Locale.ROOT);
        status = (status == null || status.isBlank()) ? "ACTIVE" : status.trim().toUpperCase(Locale.ROOT);
        availableBalance = normalize(availableBalance);
        reservedBalance = normalize(reservedBalance);
        creditLimit = normalize(creditLimit);
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        availableBalance = normalize(availableBalance);
        reservedBalance = normalize(reservedBalance);
        creditLimit = normalize(creditLimit);
        updatedAt = Instant.now();
    }

    private BigDecimal normalize(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(6, RoundingMode.HALF_UP);
    }

    public BigDecimal effectivePurchasingPower() {
        return availableBalance.add(creditLimit).subtract(reservedBalance);
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public BigDecimal getReservedBalance() {
        return reservedBalance;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setAvailableBalance(BigDecimal availableBalance) {
        this.availableBalance = normalize(availableBalance);
    }

    public void setReservedBalance(BigDecimal reservedBalance) {
        this.reservedBalance = normalize(reservedBalance);
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = normalize(creditLimit);
    }

    public void setStatus(String status) {
        this.status = status;
    }
}