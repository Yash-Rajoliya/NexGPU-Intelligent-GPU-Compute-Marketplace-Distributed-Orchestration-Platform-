CREATE TABLE IF NOT EXISTS predictions (
    prediction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    prediction_type VARCHAR(64) NOT NULL,
    scope_type VARCHAR(64) NOT NULL,
    scope_id VARCHAR(255),
    model_name VARCHAR(255) NOT NULL,
    model_version VARCHAR(128) NOT NULL,
    forecast_start_at TIMESTAMPTZ NOT NULL,
    forecast_end_at TIMESTAMPTZ NOT NULL,
    predicted_value NUMERIC(24,8) NOT NULL,
    lower_bound NUMERIC(24,8),
    upper_bound NUMERIC(24,8),
    confidence NUMERIC(8,6),
    unit VARCHAR(64),
    features JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_prediction_window
        CHECK (forecast_end_at > forecast_start_at),

    CONSTRAINT chk_prediction_confidence
        CHECK (
            confidence IS NULL
            OR (confidence >= 0 AND confidence <= 1)
        )
);

CREATE INDEX IF NOT EXISTS idx_predictions_scope_window
    ON predictions(scope_type, scope_id, forecast_start_at);

CREATE INDEX IF NOT EXISTS idx_predictions_type_created
    ON predictions(prediction_type, created_at DESC);