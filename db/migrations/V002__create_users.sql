CREATE TABLE IF NOT EXISTS users (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id) ON DELETE RESTRICT,
    external_subject VARCHAR(255),
    email VARCHAR(320) NOT NULL,
    display_name VARCHAR(255),
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    last_login_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_users_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DISABLED')),
    CONSTRAINT chk_users_updated_after_created
        CHECK (updated_at >= created_at)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_users_tenant_email
    ON users(tenant_id, lower(email));

CREATE UNIQUE INDEX IF NOT EXISTS uq_users_external_subject
    ON users(tenant_id, external_subject)
    WHERE external_subject IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_users_tenant_status
    ON users(tenant_id, status);