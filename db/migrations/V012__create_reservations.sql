CREATE TABLE IF NOT EXISTS reservations (
    reservation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id) ON DELETE RESTRICT,
    workload_id UUID REFERENCES workloads(workload_id) ON DELETE SET NULL,
    bid_id UUID REFERENCES bids(bid_id) ON DELETE SET NULL,
    provider_id UUID NOT NULL REFERENCES providers(provider_id) ON DELETE RESTRICT,
    gpu_id UUID REFERENCES gpus(gpu_id) ON DELETE RESTRICT,
    gpu_count INTEGER NOT NULL DEFAULT 1,
    agreed_price_per_gpu_hour NUMERIC(20,8) NOT NULL DEFAULT 0,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(128),
    reserved_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ,
    released_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_reservations_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),

    CONSTRAINT chk_reservations_gpu_count
        CHECK (gpu_count > 0),

    CONSTRAINT chk_reservations_price
        CHECK (agreed_price_per_gpu_hour >= 0),

    CONSTRAINT chk_reservations_currency
        CHECK (currency ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_reservations_status
        CHECK (status IN (
            'PENDING',
            'RESERVED',
            'COMMITTED',
            'ACTIVE',
            'RELEASED',
            'EXPIRED',
            'CANCELLED',
            'FAILED'
        )),

    CONSTRAINT chk_reservations_timestamps
        CHECK (
            updated_at >= created_at
            AND (expires_at IS NULL OR expires_at >= reserved_at)
            AND (released_at IS NULL OR released_at >= reserved_at)
        )
);

CREATE INDEX IF NOT EXISTS idx_reservations_tenant_status
    ON reservations(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_reservations_workload_id
    ON reservations(workload_id)
    WHERE workload_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_reservations_provider_status
    ON reservations(provider_id, status);

CREATE INDEX IF NOT EXISTS idx_reservations_gpu_active
    ON reservations(gpu_id, expires_at)
    WHERE gpu_id IS NOT NULL AND status IN ('PENDING', 'RESERVED', 'COMMITTED', 'ACTIVE');