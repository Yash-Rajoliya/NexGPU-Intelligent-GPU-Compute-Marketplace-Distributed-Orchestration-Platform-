package com.dgcm.workload.domain;

public enum WorkloadStatus {

    SUBMITTED,
    QUEUED,
    SCHEDULING,
    PLACED,
    STARTING,
    RUNNING,
    PREEMPTING,
    PREEMPTED,
    CHECKPOINTING,
    MIGRATING,
    RESUMING,
    COMPLETED,
    FAILED,
    CANCELLED
}