package com.dgcm.identity.api.model;

import java.time.Instant;
import java.util.UUID;

import com.dgcm.identity.domain.Tenant;

public record TenantResponse(
    UUID id,
    String tenantKey,
    String name,
    String status,
    String currency,
    Instant createdAt
) {

    public static TenantResponse from(Tenant tenant) {
        return new TenantResponse(
            tenant.getId(),
            tenant.getTenantKey(),
            tenant.getName(),
            tenant.getStatus(),
            tenant.getCurrency(),
            tenant.getCreatedAt()
        );
    }
}