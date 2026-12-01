CREATE TABLE IF NOT EXISTS ledger_entries (
    ledger_entry_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id) ON DELETE RESTRICT,
    account_id UUID NOT NULL,
    entry_type VARCHAR(16) NOT NULL,
    amount NUMERIC(20,8) NOT NULL,
    balance_after NUMERIC(20,8) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    transaction_group_id UUID NOT NULL,
    reference_type VARCHAR(64) NOT NULL,
    reference_id UUID,
    description TEXT,
    idempotency_key VARCHAR(128),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    posted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_ledger_entries_idempotency
        UNIQUE (tenant_id, idempotency_key),

    CONSTRAINT chk_ledger_entry_type
        CHECK (entry_type IN ('DEBIT', 'CREDIT')),

    CONSTRAINT chk_ledger_amount
        CHECK (amount > 0),

    CONSTRAINT chk_ledger_currency
        CHECK (currency ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_ledger_timestamps
        CHECK (posted_at >= created_at)
);

CREATE INDEX IF NOT EXISTS idx_ledger_entries_account_posted
    ON ledger_entries(account_id, posted_at DESC);

CREATE INDEX IF NOT EXISTS idx_ledger_entries_tenant_posted
    ON ledger_entries(tenant_id, posted_at DESC);

CREATE INDEX IF NOT EXISTS idx_ledger_entries_tx_group
    ON ledger_entries(transaction_group_id);

CREATE INDEX IF NOT EXISTS idx_ledger_entries_reference
    ON ledger_entries(reference_type, reference_id)
    WHERE reference_id IS NOT NULL;