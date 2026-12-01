CREATE TABLE IF NOT EXISTS workload_metrics (
    workload_metric_id UUID NOT NULL DEFAULT gen_random_uuid(),
    workload_id UUID NOT NULL REFERENCES workloads(workload_id) ON DELETE CASCADE,
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    metric_name VARCHAR(128) NOT NULL,
    metric_value DOUBLE PRECISION NOT NULL,
    unit VARCHAR(64),
    labels JSONB NOT NULL DEFAULT '{}'::jsonb,
    observed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (workload_metric_id)
);

CREATE INDEX IF NOT EXISTS idx_workload_metrics_workload_time
    ON workload_metrics(workload_id, observed_at DESC);

CREATE INDEX IF NOT EXISTS idx_workload_metrics_tenant_metric
    ON workload_metrics(tenant_id, metric_name, observed_at DESC);