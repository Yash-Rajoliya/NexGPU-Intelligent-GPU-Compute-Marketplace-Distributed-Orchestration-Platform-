CREATE TABLE IF NOT EXISTS idempotency_records (
    idempotency_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID REFERENCES tenants(tenant_id),
    idempotency_key VARCHAR(255) NOT NULL,
    operation VARCHAR(255) NOT NULL,
    request_hash VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'IN_PROGRESS',
    response_code INTEGER,
    response_body JSONB,
    resource_type VARCHAR(128),
    resource_id UUID,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ,

    CONSTRAINT uq_idempotency_operation_key
        UNIQUE (tenant_id, operation, idempotency_key),

    CONSTRAINT chk_idempotency_status
        CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'FAILED', 'EXPIRED'))
);

CREATE INDEX IF NOT EXISTS idx_idempotency_expiry
    ON idempotency_records(expires_at);

CREATE INDEX IF NOT EXISTS idx_idempotency_resource
    ON idempotency_records(resource_type, resource_id);