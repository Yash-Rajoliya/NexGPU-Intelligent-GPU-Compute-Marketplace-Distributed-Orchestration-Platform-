CREATE TABLE IF NOT EXISTS bids (
    bid_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id) ON DELETE RESTRICT,
    workload_id UUID REFERENCES workloads(workload_id) ON DELETE SET NULL,
    gpu_model VARCHAR(255) NOT NULL,
    gpu_count INTEGER NOT NULL,
    maximum_price_per_gpu_hour NUMERIC(20,8) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(128),
    expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_bids_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),

    CONSTRAINT chk_bids_gpu_count
        CHECK (gpu_count > 0),

    CONSTRAINT chk_bids_price
        CHECK (maximum_price_per_gpu_hour >= 0),

    CONSTRAINT chk_bids_currency
        CHECK (currency ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_bids_status
        CHECK (status IN (
            'PENDING',
            'ACTIVE',
            'ACCEPTED',
            'PARTIALLY_FILLED',
            'FILLED',
            'CANCELLED',
            'EXPIRED',
            'REJECTED'
        )),

    CONSTRAINT chk_bids_timestamps
        CHECK (
            updated_at >= created_at
            AND (expires_at IS NULL OR expires_at > created_at)
        )
);

CREATE INDEX IF NOT EXISTS idx_bids_tenant_status
    ON bids(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_bids_workload_id
    ON bids(workload_id)
    WHERE workload_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_bids_model_price
    ON bids(gpu_model, maximum_price_per_gpu_hour DESC)
    WHERE status IN ('PENDING', 'ACTIVE');