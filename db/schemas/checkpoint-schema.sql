CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE SCHEMA IF NOT EXISTS checkpoint;

CREATE TABLE IF NOT EXISTS checkpoint.checkpoints (
    checkpoint_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    workload_id UUID NOT NULL,
    sequence_number BIGINT NOT NULL,
    checkpoint_type VARCHAR(32) NOT NULL DEFAULT 'PERIODIC',
    state VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    storage_uri TEXT NOT NULL,
    object_key TEXT,
    size_bytes BIGINT NOT NULL DEFAULT 0,
    checksum VARCHAR(512),
    checksum_algorithm VARCHAR(32) NOT NULL DEFAULT 'SHA256',
    compression_algorithm VARCHAR(32),
    format VARCHAR(64),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,

    CONSTRAINT uq_checkpoint_workload_sequence
        UNIQUE (workload_id, sequence_number),
    CONSTRAINT chk_checkpoint_type
        CHECK (checkpoint_type IN ('PERIODIC', 'PREEMPTION', 'MIGRATION', 'MANUAL')),
    CONSTRAINT chk_checkpoint_state
        CHECK (state IN ('PENDING', 'CREATING', 'READY', 'RESTORING', 'DELETED', 'FAILED')),
    CONSTRAINT chk_checkpoint_size
        CHECK (size_bytes >= 0),
    CONSTRAINT chk_checkpoint_sequence
        CHECK (sequence_number >= 0),
    CONSTRAINT chk_checkpoint_timestamps
        CHECK (
            (expires_at IS NULL OR expires_at >= created_at)
            AND (deleted_at IS NULL OR deleted_at >= created_at)
        )
);

CREATE TABLE IF NOT EXISTS checkpoint.migration_jobs (
    migration_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    migration_plan_id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    workload_id UUID NOT NULL,
    checkpoint_id UUID REFERENCES checkpoint.checkpoints(checkpoint_id) ON DELETE SET NULL,
    source_node_id VARCHAR(255),
    target_node_id VARCHAR(255),
    trigger VARCHAR(64) NOT NULL,
    execution_mode VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    phase VARCHAR(64) NOT NULL DEFAULT 'PHASE_PLANNING',
    progress_percent INTEGER NOT NULL DEFAULT 0,
    failure_code VARCHAR(128),
    failure_message TEXT,
    idempotency_key VARCHAR(128),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_checkpoint_migrations_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),
    CONSTRAINT chk_checkpoint_migrations_status
        CHECK (status IN ('PENDING', 'IN_PROGRESS', 'SUCCEEDED', 'FAILED', 'CANCELLED', 'TIMED_OUT')),
    CONSTRAINT chk_checkpoint_migrations_progress
        CHECK (progress_percent >= 0 AND progress_percent <= 100),
    CONSTRAINT chk_checkpoint_migrations_timestamps
        CHECK (
            updated_at >= created_at
            AND (completed_at IS NULL OR started_at IS NULL OR completed_at >= started_at)
        )
);

CREATE TABLE IF NOT EXISTS checkpoint.recovery_jobs (
    recovery_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recovery_plan_id UUID NOT NULL,
    migration_id UUID REFERENCES checkpoint.migration_jobs(migration_id) ON DELETE SET NULL,
    tenant_id UUID NOT NULL,
    workload_id UUID NOT NULL,
    checkpoint_id UUID NOT NULL REFERENCES checkpoint.checkpoints(checkpoint_id) ON DELETE RESTRICT,
    strategy VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    attempt_count INTEGER NOT NULL DEFAULT 0,
    max_attempts INTEGER NOT NULL DEFAULT 3,
    restored_bytes BIGINT NOT NULL DEFAULT 0,
    progress_percent INTEGER NOT NULL DEFAULT 0,
    failure_code VARCHAR(128),
    failure_message TEXT,
    idempotency_key VARCHAR(128),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_checkpoint_recoveries_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),
    CONSTRAINT chk_checkpoint_recoveries_status
        CHECK (status IN (
            'PENDING',
            'VALIDATING',
            'WAITING_FOR_CAPACITY',
            'RESTORING',
            'STARTING',
            'RUNNING',
            'COMPLETED',
            'FAILED',
            'CANCELLED'
        )),
    CONSTRAINT chk_checkpoint_recoveries_attempts
        CHECK (attempt_count >= 0 AND max_attempts >= 1),
    CONSTRAINT chk_checkpoint_recoveries_bytes
        CHECK (restored_bytes >= 0),
    CONSTRAINT chk_checkpoint_recoveries_progress
        CHECK (progress_percent >= 0 AND progress_percent <= 100),
    CONSTRAINT chk_checkpoint_recoveries_timestamps
        CHECK (
            updated_at >= created_at
            AND (completed_at IS NULL OR started_at IS NULL OR completed_at >= started_at)
        )
);

CREATE INDEX IF NOT EXISTS idx_checkpoint_checkpoints_workload_seq
    ON checkpoint.checkpoints(workload_id, sequence_number DESC)
    WHERE state = 'READY';

CREATE INDEX IF NOT EXISTS idx_checkpoint_migrations_workload_status
    ON checkpoint.migration_jobs(workload_id, status);

CREATE INDEX IF NOT EXISTS idx_checkpoint_recoveries_workload_status
    ON checkpoint.recovery_jobs(workload_id, status);