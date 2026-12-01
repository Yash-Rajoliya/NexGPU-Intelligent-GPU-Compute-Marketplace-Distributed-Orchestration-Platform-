CREATE TABLE IF NOT EXISTS prediction_metrics (
    prediction_metric_id UUID NOT NULL DEFAULT gen_random_uuid(),
    prediction_id UUID NOT NULL REFERENCES predictions(prediction_id) ON DELETE CASCADE,
    metric_name VARCHAR(128) NOT NULL,
    metric_value DOUBLE PRECISION NOT NULL,
    unit VARCHAR(64),
    labels JSONB NOT NULL DEFAULT '{}'::jsonb,
    observed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (prediction_metric_id)
);

CREATE INDEX IF NOT EXISTS idx_prediction_metrics_prediction_time
    ON prediction_metrics(prediction_id, observed_at DESC);

CREATE INDEX IF NOT EXISTS idx_prediction_metrics_name_time
    ON prediction_metrics(metric_name, observed_at DESC);