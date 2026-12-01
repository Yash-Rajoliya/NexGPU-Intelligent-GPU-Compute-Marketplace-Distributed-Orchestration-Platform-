CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE SCHEMA IF NOT EXISTS workload;

CREATE TABLE IF NOT EXISTS workload.workloads (
    workload_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    user_id UUID,
    name VARCHAR(255) NOT NULL,
    image VARCHAR(2048) NOT NULL,
    command TEXT,
    args JSONB NOT NULL DEFAULT '[]'::jsonb,
    status VARCHAR(32) NOT NULL DEFAULT 'CREATED',
    priority VARCHAR(32) NOT NULL DEFAULT 'NORMAL',
    gpu_count INTEGER NOT NULL DEFAULT 0,
    gpu_model VARCHAR(255),
    min_gpu_memory_mib BIGINT NOT NULL DEFAULT 0,
    deadline_at TIMESTAMPTZ,
    expected_runtime_seconds BIGINT,
    restart_policy VARCHAR(32) NOT NULL DEFAULT 'ON_FAILURE',
    checkpoint_policy VARCHAR(64) NOT NULL DEFAULT 'DISABLED',
    labels JSONB NOT NULL DEFAULT '{}'::jsonb,
    environment JSONB NOT NULL DEFAULT '{}'::jsonb,
    failure_code VARCHAR(128),
    failure_message TEXT,
    restart_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_workload_status
        CHECK (status IN (
            'CREATED',
            'QUEUED',
            'SCHEDULING',
            'RESERVED',
            'STARTING',
            'RUNNING',
            'CHECKPOINTING',
            'PREEMPTED',
            'COMPLETED',
            'FAILED',
            'CANCELLED'
        )),
    CONSTRAINT chk_workload_priority
        CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_workload_gpu_count
        CHECK (gpu_count >= 0),
    CONSTRAINT chk_workload_min_gpu_memory
        CHECK (min_gpu_memory_mib >= 0),
    CONSTRAINT chk_workload_expected_runtime
        CHECK (expected_runtime_seconds IS NULL OR expected_runtime_seconds > 0),
    CONSTRAINT chk_workload_restart_policy
        CHECK (restart_policy IN ('NEVER', 'ON_FAILURE', 'ALWAYS')),
    CONSTRAINT chk_workload_checkpoint_policy
        CHECK (checkpoint_policy IN ('DISABLED', 'PERIODIC', 'ON_PREEMPTION', 'PERIODIC_AND_ON_PREEMPTION')),
    CONSTRAINT chk_workload_restart_count
        CHECK (restart_count >= 0),
    CONSTRAINT chk_workload_timestamps
        CHECK (
            updated_at >= created_at
            AND (started_at IS NULL OR started_at >= created_at)
            AND (completed_at IS NULL OR started_at IS NULL OR completed_at >= started_at)
        )
);

CREATE TABLE IF NOT EXISTS workload.placements (
    placement_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    workload_id UUID NOT NULL REFERENCES workload.workloads(workload_id) ON DELETE CASCADE,
    tenant_id UUID NOT NULL,
    provider_id UUID,
    cluster_id UUID,
    node_id VARCHAR(255),
    gpu_ids JSONB NOT NULL DEFAULT '[]'::jsonb,
    status VARCHAR(32) NOT NULL DEFAULT 'RESERVED',
    fence_token BIGINT NOT NULL DEFAULT 0,
    lease_expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_workload_placements_status
        CHECK (status IN ('RESERVED', 'COMMITTED', 'RUNNING', 'DRAINING', 'RELEASED', 'FAILED')),
    CONSTRAINT chk_workload_placements_fence_token
        CHECK (fence_token >= 0),
    CONSTRAINT chk_workload_placements_timestamps
        CHECK (updated_at >= created_at)
);

CREATE TABLE IF NOT EXISTS workload.state_transitions (
    transition_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    workload_id UUID NOT NULL REFERENCES workload.workloads(workload_id) ON DELETE CASCADE,
    from_status VARCHAR(32),
    to_status VARCHAR(32) NOT NULL,
    reason TEXT,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_workload_workloads_tenant_status
    ON workload.workloads(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_workload_workloads_active
    ON workload.workloads(tenant_id, created_at DESC)
    WHERE status IN ('QUEUED', 'SCHEDULING', 'RESERVED', 'STARTING', 'RUNNING', 'CHECKPOINTING', 'PREEMPTED');

CREATE INDEX IF NOT EXISTS idx_workload_placements_workload_status
    ON workload.placements(workload_id, status);

CREATE INDEX IF NOT EXISTS idx_workload_state_transitions_workload_time
    ON workload.state_transitions(workload_id, occurred_at DESC);