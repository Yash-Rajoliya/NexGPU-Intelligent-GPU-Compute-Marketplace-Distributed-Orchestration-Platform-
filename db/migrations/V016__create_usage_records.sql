CREATE TABLE IF NOT EXISTS usage_records (
    usage_record_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    workload_id UUID REFERENCES workloads(workload_id),
    provider_id UUID REFERENCES providers(provider_id),
    cluster_id UUID REFERENCES clusters(cluster_id),
    gpu_id UUID REFERENCES gpus(gpu_id),
    placement_id UUID REFERENCES workload_placements(placement_id),
    metric_type VARCHAR(64) NOT NULL,
    quantity NUMERIC(24,8) NOT NULL,
    unit VARCHAR(32) NOT NULL,
    price_per_unit NUMERIC(20,8),
    amount NUMERIC(20,8),
    currency CHAR(3),
    started_at TIMESTAMPTZ NOT NULL,
    ended_at TIMESTAMPTZ,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,

    CONSTRAINT chk_usage_quantity
        CHECK (quantity >= 0),

    CONSTRAINT chk_usage_window
        CHECK (ended_at IS NULL OR ended_at >= started_at)
);

CREATE INDEX IF NOT EXISTS idx_usage_tenant_time
    ON usage_records(tenant_id, recorded_at DESC);

CREATE INDEX IF NOT EXISTS idx_usage_workload_time
    ON usage_records(workload_id, recorded_at DESC);

CREATE INDEX IF NOT EXISTS idx_usage_provider_time
    ON usage_records(provider_id, recorded_at DESC);