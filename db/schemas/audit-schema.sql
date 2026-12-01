CREATE SCHEMA IF NOT EXISTS audit;

CREATE TABLE IF NOT EXISTS audit.events (
    event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    tenant_id UUID,
    principal_id UUID,

    event_type VARCHAR(128) NOT NULL,
    action VARCHAR(128) NOT NULL,

    resource_type VARCHAR(128) NOT NULL,
    resource_id VARCHAR(255),

    outcome VARCHAR(32) NOT NULL,

    source_service VARCHAR(128) NOT NULL,

    request_id VARCHAR(255),
    correlation_id VARCHAR(255),

    source_ip INET,
    user_agent TEXT,

    before_state JSONB,
    after_state JSONB,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,

    occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_audit_events_outcome
        CHECK (outcome IN (
            'SUCCESS',
            'FAILURE',
            'DENIED'
        ))
);

CREATE INDEX IF NOT EXISTS idx_audit_events_tenant_time
    ON audit.events(tenant_id, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_events_principal_time
    ON audit.events(principal_id, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_events_resource
    ON audit.events(resource_type, resource_id, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_events_type_time
    ON audit.events(event_type, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_events_request
    ON audit.events(request_id)
    WHERE request_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_audit_events_correlation
    ON audit.events(correlation_id)
    WHERE correlation_id IS NOT NULL;

COMMENT ON SCHEMA audit IS
    'Append-oriented security and operational audit records.';

COMMENT ON TABLE audit.events IS
    'Immutable logical audit trail for security-sensitive and administrative actions.';

REVOKE UPDATE, DELETE
ON audit.events
FROM PUBLIC;

REVOKE TRUNCATE
ON audit.events
FROM PUBLIC;