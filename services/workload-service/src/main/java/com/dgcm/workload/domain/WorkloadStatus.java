package com.dgcm.workload.domain;

import java.util.EnumSet;
import java.util.Set;

public enum WorkloadStatus {
    SUBMITTED,
    VALIDATED,
    QUEUED,
    SCHEDULING,
    RESERVED,
    STARTING,
    RUNNING,
    CHECKPOINTING,
    PREEMPTED,
    COMPLETED,
    FAILED,
    CANCELLED;

    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }

    public boolean isActive() {
        return this == SCHEDULING
                || this == RESERVED
                || this == STARTING
                || this == RUNNING
                || this == CHECKPOINTING;
    }

    public Set<WorkloadStatus> allowedTransitions() {
        return switch (this) {
            case SUBMITTED -> EnumSet.of(VALIDATED, QUEUED, FAILED, CANCELLED);
            case VALIDATED -> EnumSet.of(QUEUED, SCHEDULING, FAILED, CANCELLED);
            case QUEUED -> EnumSet.of(SCHEDULING, RESERVED, FAILED, CANCELLED);
            case SCHEDULING -> EnumSet.of(QUEUED, RESERVED, FAILED, CANCELLED);
            case RESERVED -> EnumSet.of(STARTING, QUEUED, PREEMPTED, FAILED, CANCELLED);
            case STARTING -> EnumSet.of(RUNNING, PREEMPTED, FAILED, CANCELLED);
            case RUNNING -> EnumSet.of(CHECKPOINTING, PREEMPTED, COMPLETED, FAILED, CANCELLED);
            case CHECKPOINTING -> EnumSet.of(RUNNING, PREEMPTED, FAILED, CANCELLED);
            case PREEMPTED -> EnumSet.of(QUEUED, SCHEDULING, FAILED, CANCELLED);
            case COMPLETED, FAILED, CANCELLED -> EnumSet.noneOf(WorkloadStatus.class);
        };
    }

    public boolean canTransitionTo(WorkloadStatus target) {
        if (target == null) {
            return false;
        }
        return allowedTransitions().contains(target);
    }
}