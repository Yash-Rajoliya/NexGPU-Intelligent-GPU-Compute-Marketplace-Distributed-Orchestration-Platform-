CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE SCHEMA IF NOT EXISTS billing;

CREATE TABLE IF NOT EXISTS billing.usage_records (
    usage_record_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    workload_id UUID,
    provider_id UUID,
    cluster_id UUID,
    gpu_id UUID,
    placement_id UUID,
    metric_type VARCHAR(64) NOT NULL,
    quantity NUMERIC(24, 8) NOT NULL,
    unit VARCHAR(32) NOT NULL,
    price_per_unit NUMERIC(20, 8),
    amount NUMERIC(20, 8),
    currency CHAR(3),
    started_at TIMESTAMPTZ NOT NULL,
    ended_at TIMESTAMPTZ,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,

    CONSTRAINT chk_billing_usage_quantity
        CHECK (quantity >= 0),
    CONSTRAINT chk_billing_usage_price_per_unit
        CHECK (price_per_unit IS NULL OR price_per_unit >= 0),
    CONSTRAINT chk_billing_usage_amount
        CHECK (amount IS NULL OR amount >= 0),
    CONSTRAINT chk_billing_usage_currency
        CHECK (currency IS NULL OR currency ~ '^[A-Z]{3}$'),
    CONSTRAINT chk_billing_usage_window
        CHECK (ended_at IS NULL OR ended_at >= started_at),
    CONSTRAINT chk_billing_usage_recorded
        CHECK (recorded_at >= started_at)
);

CREATE TABLE IF NOT EXISTS billing.invoices (
    invoice_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_number VARCHAR(64) NOT NULL UNIQUE,
    tenant_id UUID NOT NULL,
    billing_period_start TIMESTAMPTZ NOT NULL,
    billing_period_end TIMESTAMPTZ NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    subtotal NUMERIC(20, 8) NOT NULL DEFAULT 0,
    tax_amount NUMERIC(20, 8) NOT NULL DEFAULT 0,
    discount_amount NUMERIC(20, 8) NOT NULL DEFAULT 0,
    total_amount NUMERIC(20, 8) NOT NULL DEFAULT 0,
    amount_paid NUMERIC(20, 8) NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    issued_at TIMESTAMPTZ,
    due_at TIMESTAMPTZ,
    paid_at TIMESTAMPTZ,
    idempotency_key VARCHAR(128),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_billing_invoices_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),
    CONSTRAINT chk_billing_invoices_currency
        CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT chk_billing_invoices_amounts
        CHECK (
            subtotal >= 0
            AND tax_amount >= 0
            AND discount_amount >= 0
            AND total_amount >= 0
            AND amount_paid >= 0
        ),
    CONSTRAINT chk_billing_invoices_status
        CHECK (status IN ('DRAFT', 'ISSUED', 'PAID', 'PARTIALLY_PAID', 'OVERDUE', 'VOID', 'FAILED')),
    CONSTRAINT chk_billing_invoices_period
        CHECK (billing_period_end >= billing_period_start AND updated_at >= created_at)
);

CREATE TABLE IF NOT EXISTS billing.invoice_line_items (
    line_item_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_id UUID NOT NULL REFERENCES billing.invoices(invoice_id) ON DELETE CASCADE,
    usage_record_id UUID REFERENCES billing.usage_records(usage_record_id) ON DELETE SET NULL,
    description TEXT NOT NULL,
    quantity NUMERIC(24, 8) NOT NULL DEFAULT 1,
    unit_price NUMERIC(20, 8) NOT NULL DEFAULT 0,
    amount NUMERIC(20, 8) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_billing_line_items_quantity
        CHECK (quantity >= 0),
    CONSTRAINT chk_billing_line_items_unit_price
        CHECK (unit_price >= 0),
    CONSTRAINT chk_billing_line_items_amount
        CHECK (amount >= 0)
);

CREATE TABLE IF NOT EXISTS billing.ledger_entries (
    ledger_entry_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    account_id UUID NOT NULL,
    entry_type VARCHAR(16) NOT NULL,
    amount NUMERIC(20, 8) NOT NULL,
    balance_after NUMERIC(20, 8) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    transaction_group_id UUID NOT NULL,
    reference_type VARCHAR(64) NOT NULL,
    reference_id UUID,
    description TEXT,
    idempotency_key VARCHAR(128),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    posted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_billing_ledger_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),
    CONSTRAINT chk_billing_ledger_entry_type
        CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    CONSTRAINT chk_billing_ledger_amount
        CHECK (amount > 0),
    CONSTRAINT chk_billing_ledger_currency
        CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT chk_billing_ledger_timestamps
        CHECK (posted_at >= created_at)
);

CREATE INDEX IF NOT EXISTS idx_billing_usage_tenant_time
    ON billing.usage_records(tenant_id, recorded_at DESC);

CREATE INDEX IF NOT EXISTS idx_billing_invoices_tenant_status
    ON billing.invoices(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_billing_line_items_invoice
    ON billing.invoice_line_items(invoice_id);

CREATE INDEX IF NOT EXISTS idx_billing_ledger_account_posted
    ON billing.ledger_entries(account_id, posted_at DESC);

CREATE INDEX IF NOT EXISTS idx_billing_ledger_tx_group
    ON billing.ledger_entries(transaction_group_id);