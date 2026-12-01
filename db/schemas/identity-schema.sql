CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE SCHEMA IF NOT EXISTS identity;

CREATE TABLE IF NOT EXISTS identity.tenants (
    tenant_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_key VARCHAR(128) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    billing_email VARCHAR(320),
    default_currency CHAR(3) NOT NULL DEFAULT 'USD',
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_identity_tenants_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DELETED')),
    CONSTRAINT chk_identity_tenants_currency
        CHECK (default_currency ~ '^[A-Z]{3}$'),
    CONSTRAINT chk_identity_tenants_timestamps
        CHECK (updated_at >= created_at)
);

CREATE TABLE IF NOT EXISTS identity.users (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES identity.tenants(tenant_id) ON DELETE RESTRICT,
    external_subject VARCHAR(255),
    email VARCHAR(320) NOT NULL,
    display_name VARCHAR(255),
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    last_login_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_identity_users_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DISABLED')),
    CONSTRAINT chk_identity_users_timestamps
        CHECK (updated_at >= created_at)
);

CREATE TABLE IF NOT EXISTS identity.api_keys (
    api_key_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES identity.tenants(tenant_id) ON DELETE CASCADE,
    user_id UUID REFERENCES identity.users(user_id) ON DELETE SET NULL,
    key_prefix VARCHAR(32) NOT NULL,
    key_hash VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    scopes JSONB NOT NULL DEFAULT '[]'::jsonb,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    expires_at TIMESTAMPTZ,
    last_used_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    revoked_at TIMESTAMPTZ,

    CONSTRAINT chk_identity_api_keys_status
        CHECK (status IN ('ACTIVE', 'REVOKED', 'EXPIRED')),
    CONSTRAINT chk_identity_api_keys_timestamps
        CHECK (
            (expires_at IS NULL OR expires_at > created_at)
            AND (revoked_at IS NULL OR revoked_at >= created_at)
        )
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_identity_users_tenant_email
    ON identity.users(tenant_id, lower(email));

CREATE UNIQUE INDEX IF NOT EXISTS uq_identity_users_tenant_external_subject
    ON identity.users(tenant_id, external_subject)
    WHERE external_subject IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_identity_users_tenant_status
    ON identity.users(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_identity_api_keys_tenant_status
    ON identity.api_keys(tenant_id, status);