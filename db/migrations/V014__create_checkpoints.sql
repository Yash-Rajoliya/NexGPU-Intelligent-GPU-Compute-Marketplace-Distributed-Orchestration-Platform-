CREATE TABLE IF NOT EXISTS checkpoints (
    checkpoint_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    workload_id UUID NOT NULL REFERENCES workloads(workload_id),
    sequence_number BIGINT NOT NULL,
    state VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    storage_uri TEXT NOT NULL,
    object_key TEXT,
    size_bytes BIGINT NOT NULL DEFAULT 0,
    checksum VARCHAR(512),
    format VARCHAR(64),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,

    CONSTRAINT uq_checkpoint_sequence
        UNIQUE (workload_id, sequence_number),

    CONSTRAINT chk_checkpoint_state
        CHECK (state IN (
            'PENDING',
            'CREATING',
            'READY',
            'RESTORING',
            'DELETED',
            'FAILED'
        )),

    CONSTRAINT chk_checkpoint_size
        CHECK (size_bytes >= 0),

    CONSTRAINT chk_checkpoint_sequence
        CHECK (sequence_number >= 0)
);

CREATE INDEX IF NOT EXISTS idx_checkpoints_workload_created
    ON checkpoints(workload_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_checkpoints_tenant
    ON checkpoints(tenant_id);

CREATE INDEX IF NOT EXISTS idx_checkpoints_expiry
    ON checkpoints(expires_at)
    WHERE expires_at IS NOT NULL;