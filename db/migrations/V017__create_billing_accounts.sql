CREATE TABLE IF NOT EXISTS billing_accounts (
    billing_account_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    account_number VARCHAR(128) NOT NULL UNIQUE,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    credit_limit NUMERIC(20,8) NOT NULL DEFAULT 0,
    current_balance NUMERIC(20,8) NOT NULL DEFAULT 0,
    available_credit NUMERIC(20,8) NOT NULL DEFAULT 0,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_billing_account_tenant
        UNIQUE (tenant_id),

    CONSTRAINT chk_billing_account_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'CLOSED')),

    CONSTRAINT chk_billing_account_currency
        CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX IF NOT EXISTS idx_billing_accounts_status
    ON billing_accounts(status);