CREATE TABLE IF NOT EXISTS market_metrics (
    market_metric_id UUID NOT NULL DEFAULT gen_random_uuid(),
    provider_id UUID REFERENCES providers(provider_id),
    gpu_model VARCHAR(255),
    region VARCHAR(128),
    metric_name VARCHAR(128) NOT NULL,
    metric_value DOUBLE PRECISION NOT NULL,
    currency CHAR(3),
    labels JSONB NOT NULL DEFAULT '{}'::jsonb,
    observed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (market_metric_id)
);

CREATE INDEX IF NOT EXISTS idx_market_metrics_scope_time
    ON market_metrics(provider_id, gpu_model, region, observed_at DESC);

CREATE INDEX IF NOT EXISTS idx_market_metrics_name_time
    ON market_metrics(metric_name, observed_at DESC);