CREATE TABLE IF NOT EXISTS billing_transactions (
    transaction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    billing_account_id UUID NOT NULL REFERENCES billing_accounts(billing_account_id),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    transaction_type VARCHAR(32) NOT NULL,
    reference_type VARCHAR(64),
    reference_id UUID,
    amount NUMERIC(20,8) NOT NULL,
    currency CHAR(3) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    description TEXT,
    idempotency_key VARCHAR(255),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ,

    CONSTRAINT chk_billing_transaction_type
        CHECK (transaction_type IN (
            'CHARGE',
            'CREDIT',
            'REFUND',
            'ADJUSTMENT',
            'FEE'
        )),

    CONSTRAINT chk_billing_transaction_status
        CHECK (status IN (
            'PENDING',
            'COMPLETED',
            'FAILED',
            'REVERSED'
        )),

    CONSTRAINT chk_billing_transaction_currency
        CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_billing_transaction_idempotency
    ON billing_transactions(tenant_id, idempotency_key)
    WHERE idempotency_key IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_billing_transactions_account
    ON billing_transactions(billing_account_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_billing_transactions_reference
    ON billing_transactions(reference_type, reference_id);