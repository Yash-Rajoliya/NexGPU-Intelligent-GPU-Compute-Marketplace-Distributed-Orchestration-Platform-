CREATE TABLE IF NOT EXISTS checkpoint_migrations (
    migration_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    workload_id UUID NOT NULL REFERENCES workloads(workload_id),
    checkpoint_id UUID NOT NULL REFERENCES checkpoints(checkpoint_id),
    source_provider_id UUID REFERENCES providers(provider_id),
    source_cluster_id UUID REFERENCES clusters(cluster_id),
    source_node_id VARCHAR(255),
    target_provider_id UUID REFERENCES providers(provider_id),
    target_cluster_id UUID REFERENCES clusters(cluster_id),
    target_node_id VARCHAR(255),
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    failure_code VARCHAR(128),
    failure_message TEXT,
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_checkpoint_migration_status
        CHECK (status IN (
            'PENDING',
            'VALIDATING',
            'TRANSFERRING',
            'RESTORING',
            'COMPLETED',
            'FAILED',
            'CANCELLED'
        ))
);

CREATE INDEX IF NOT EXISTS idx_checkpoint_migrations_workload
    ON checkpoint_migrations(workload_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_checkpoint_migrations_status
    ON checkpoint_migrations(status, created_at);