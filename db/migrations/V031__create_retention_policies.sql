CREATE TABLE IF NOT EXISTS retention_policies (
    retention_policy_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    resource_type VARCHAR(128) NOT NULL UNIQUE,
    retention_days INTEGER NOT NULL,
    deletion_strategy VARCHAR(32) NOT NULL DEFAULT 'DELETE',
    legal_hold_supported BOOLEAN NOT NULL DEFAULT TRUE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_retention_days
        CHECK (retention_days > 0),

    CONSTRAINT chk_retention_strategy
        CHECK (deletion_strategy IN (
            'DELETE',
            'ARCHIVE',
            'ANONYMIZE'
        ))
);

INSERT INTO retention_policies (
    resource_type,
    retention_days,
    deletion_strategy
)
VALUES
    ('AUDIT_LOG', 2555, 'ARCHIVE'),
    ('USAGE_RECORD', 2555, 'ARCHIVE'),
    ('OUTBOX_EVENT', 30, 'DELETE'),
    ('CHECKPOINT', 90, 'DELETE'),
    ('WORKLOAD_METRIC', 180, 'DELETE'),
    ('MARKET_METRIC', 365, 'ARCHIVE'),
    ('CHECKPOINT_METRIC', 180, 'DELETE'),
    ('PREDICTION_METRIC', 365, 'DELETE')
ON CONFLICT (resource_type) DO NOTHING;