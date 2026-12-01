CREATE TABLE IF NOT EXISTS workload_placements (
    placement_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    workload_id UUID NOT NULL REFERENCES workloads(workload_id),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    provider_id UUID NOT NULL REFERENCES providers(provider_id),
    cluster_id UUID NOT NULL REFERENCES clusters(cluster_id),
    node_id VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    score NUMERIC(12,6),
    price_per_gpu_hour NUMERIC(20,8),
    estimated_cost NUMERIC(20,8),
    currency CHAR(3),
    scheduling_reason TEXT,
    expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    committed_at TIMESTAMPTZ,
    released_at TIMESTAMPTZ,

    CONSTRAINT chk_placement_status
        CHECK (status IN (
            'PENDING',
            'RESERVED',
            'COMMITTED',
            'RUNNING',
            'RELEASED',
            'FAILED',
            'EXPIRED'
        )),

    CONSTRAINT chk_placement_score
        CHECK (score IS NULL OR score >= 0)
);

CREATE INDEX IF NOT EXISTS idx_placements_workload
    ON workload_placements(workload_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_placements_tenant_status
    ON workload_placements(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_placements_cluster_status
    ON workload_placements(cluster_id, status);