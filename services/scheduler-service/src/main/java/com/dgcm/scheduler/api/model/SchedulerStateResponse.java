package com.dgcm.scheduler.api.model;

import java.time.Instant;
import java.util.UUID;

public record SchedulerStateResponse(
    UUID workloadId,
    String state,
    int attemptCount,
    long version,
    Instant nextAttemptAt,
    String lastFailure,
    Instant updatedAt
) {}