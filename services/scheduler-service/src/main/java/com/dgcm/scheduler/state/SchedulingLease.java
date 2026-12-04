package com.dgcm.scheduler.state;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record SchedulingLease(
        UUID workloadId,
        String holderInstanceId,
        Instant acquiredAt,
        Instant expiresAt
) {
    public static SchedulingLease acquire(UUID workloadId, String holderInstanceId, Duration ttl) {
        Instant now = Instant.now();
        return new SchedulingLease(workloadId, holderInstanceId, now, now.plus(ttl));
    }

    public boolean isExpiredAt(Instant now) {
        return !now.isBefore(expiresAt);
    }
}