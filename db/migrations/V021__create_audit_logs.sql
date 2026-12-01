CREATE TABLE IF NOT EXISTS audit_logs (
    audit_log_id UUID NOT NULL DEFAULT gen_random_uuid(),
    tenant_id UUID REFERENCES tenants(tenant_id),
    principal_id UUID,
    action VARCHAR(128) NOT NULL,
    resource_type VARCHAR(128) NOT NULL,
    resource_id VARCHAR(255),
    outcome VARCHAR(32) NOT NULL,
    source_service VARCHAR(128) NOT NULL,
    request_id VARCHAR(255),
    correlation_id VARCHAR(255),
    ip_address INET,
    user_agent TEXT,
    before_state JSONB,
    after_state JSONB,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_audit_outcome
        CHECK (outcome IN ('SUCCESS', 'FAILURE', 'DENIED'))
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_tenant_time
    ON audit_logs(tenant_id, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_logs_resource
    ON audit_logs(resource_type, resource_id, occurred_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_logs_principal
    ON audit_logs(principal_id, occurred_at DESC);