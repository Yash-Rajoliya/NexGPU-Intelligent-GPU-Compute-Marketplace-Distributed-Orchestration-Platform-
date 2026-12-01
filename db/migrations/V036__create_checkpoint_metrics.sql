CREATE TABLE IF NOT EXISTS checkpoint_metrics (
    checkpoint_metric_id UUID NOT NULL DEFAULT gen_random_uuid(),
    checkpoint_id UUID NOT NULL REFERENCES checkpoints(checkpoint_id) ON DELETE CASCADE,
    workload_id UUID NOT NULL REFERENCES workloads(workload_id),
    metric_name VARCHAR(128) NOT NULL,
    metric_value DOUBLE PRECISION NOT NULL,
    unit VARCHAR(64),
    labels JSONB NOT NULL DEFAULT '{}'::jsonb,
    observed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (checkpoint_metric_id)
);

CREATE INDEX IF NOT EXISTS idx_checkpoint_metrics_checkpoint_time
    ON checkpoint_metrics(checkpoint_id, observed_at DESC);

CREATE INDEX IF NOT EXISTS idx_checkpoint_metrics_workload_time
    ON checkpoint_metrics(workload_id, observed_at DESC);