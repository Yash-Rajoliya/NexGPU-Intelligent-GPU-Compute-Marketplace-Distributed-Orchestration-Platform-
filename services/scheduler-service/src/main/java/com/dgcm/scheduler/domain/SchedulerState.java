package com.dgcm.scheduler.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scheduler_state")
public class SchedulerState {
    @Id
    @Column(name = "workload_id", nullable = false)
    private UUID workloadId;

    @Column(name = "scheduling_status", nullable = false)
    private String state;

    @Column(name = "placement_id")
    private UUID placementId;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "last_failure", length = 2000)
    private String lastFailure;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SchedulerState() {}

    public static SchedulerState create(UUID workloadId) {
        if (workloadId == null) throw new IllegalArgumentException("workloadId is required");
        SchedulerState s = new SchedulerState();
        s.workloadId = workloadId;
        s.state = "PENDING";
        s.attemptCount = 0;
        s.version = 0;
        s.updatedAt = Instant.now();
        return s;
    }

    public void markScheduled(UUID placementId) {
        if (placementId == null) throw new IllegalArgumentException("placementId is required");
        this.placementId = placementId;
        this.state = "SCHEDULED";
        this.lastFailure = null;
        this.nextAttemptAt = null;
        this.updatedAt = Instant.now();
    }

    public void markFailed(String reason, Instant retryAt) {
        this.attemptCount++;
        this.state = "RETRY_WAIT";
        this.lastFailure = reason == null ? "unspecified scheduling failure" : reason;
        this.nextAttemptAt = retryAt;
        this.updatedAt = Instant.now();
    }

    public UUID getWorkloadId() { return workloadId; }
    public String getState() { return state; }
    public UUID getPlacementId() { return placementId; }
    public int getAttemptCount() { return attemptCount; }
    public String getLastFailure() { return lastFailure; }
    public Instant getNextAttemptAt() { return nextAttemptAt; }
    public long getVersion() { return version; }
    public Instant getUpdatedAt() { return updatedAt; }
}