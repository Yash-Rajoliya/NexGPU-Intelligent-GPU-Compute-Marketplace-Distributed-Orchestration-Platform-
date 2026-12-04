package com.dgcm.marketplace.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "marketplace_settlements",
       indexes = @Index(name = "idx_settlement_match", columnList = "match_id"))
public class Settlement {
    public enum Status { PENDING, FINALIZED, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "match_id", nullable = false, unique = true)
    private UUID matchId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "gross_amount", nullable = false, precision = 19, scale = 6)
    private BigDecimal grossAmount;

    @Column(name = "platform_fee", nullable = false, precision = 19, scale = 6)
    private BigDecimal platformFee;

    @Column(name = "provider_amount", nullable = false, precision = 19, scale = 6)
    private BigDecimal providerAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "finalized_at")
    private Instant finalizedAt;

    protected Settlement() {}

    public static Settlement create(UUID matchId, UUID tenantId, UUID providerId,
            BigDecimal grossAmount, BigDecimal platformFee) {
        if (grossAmount == null || platformFee == null
                || grossAmount.signum() < 0 || platformFee.signum() < 0
                || platformFee.compareTo(grossAmount) > 0) {
            throw new IllegalArgumentException("Invalid settlement amounts");
        }
        Settlement s = new Settlement();
        s.matchId = matchId;
        s.tenantId = tenantId;
        s.providerId = providerId;
        s.grossAmount = grossAmount;
        s.platformFee = platformFee;
        s.providerAmount = grossAmount.subtract(platformFee);
        return s;
    }

    public void finalizeSettlement() {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending settlements can be finalized");
        }
        status = Status.FINALIZED;
        finalizedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getMatchId() { return matchId; }
    public UUID getTenantId() { return tenantId; }
    public UUID getProviderId() { return providerId; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public BigDecimal getPlatformFee() { return platformFee; }
    public BigDecimal getProviderAmount() { return providerAmount; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getFinalizedAt() { return finalizedAt; }
}