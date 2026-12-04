package com.dgcm.checkpoint.domain;

public enum MigrationStatus {
    REQUESTED,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    CANCELLED
}