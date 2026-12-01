CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE SCHEMA IF NOT EXISTS marketplace;

CREATE TABLE IF NOT EXISTS marketplace.auctions (
    auction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gpu_model VARCHAR(255) NOT NULL,
    region_code VARCHAR(64),
    pricing_mode VARCHAR(32) NOT NULL DEFAULT 'SPOT',
    mechanism VARCHAR(64) NOT NULL DEFAULT 'CONTINUOUS_DOUBLE_AUCTION',
    status VARCHAR(32) NOT NULL DEFAULT 'SCHEDULED',
    reserve_price_per_gpu_hour NUMERIC(20, 8) NOT NULL DEFAULT 0,
    clearing_price_per_gpu_hour NUMERIC(20, 8),
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    cleared_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_marketplace_auctions_pricing_mode
        CHECK (pricing_mode IN ('SPOT', 'ON_DEMAND', 'RESERVED')),
    CONSTRAINT chk_marketplace_auctions_status
        CHECK (status IN ('SCHEDULED', 'RUNNING', 'CLEARING', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_marketplace_auctions_reserve_price
        CHECK (reserve_price_per_gpu_hour >= 0),
    CONSTRAINT chk_marketplace_auctions_clearing_price
        CHECK (clearing_price_per_gpu_hour IS NULL OR clearing_price_per_gpu_hour >= 0),
    CONSTRAINT chk_marketplace_auctions_currency
        CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT chk_marketplace_auctions_window
        CHECK (ends_at > starts_at)
);

CREATE TABLE IF NOT EXISTS marketplace.bids (
    bid_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    user_id UUID,
    workload_id UUID,
    auction_id UUID REFERENCES marketplace.auctions(auction_id) ON DELETE SET NULL,
    region_code VARCHAR(64),
    gpu_model VARCHAR(255) NOT NULL,
    gpu_count INTEGER NOT NULL,
    filled_gpu_count INTEGER NOT NULL DEFAULT 0,
    maximum_price_per_gpu_hour NUMERIC(20, 8) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    allow_partial_fill BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(128),
    expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_marketplace_bids_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),
    CONSTRAINT chk_marketplace_bids_gpu_count
        CHECK (gpu_count > 0),
    CONSTRAINT chk_marketplace_bids_filled_count
        CHECK (filled_gpu_count >= 0 AND filled_gpu_count <= gpu_count),
    CONSTRAINT chk_marketplace_bids_price
        CHECK (maximum_price_per_gpu_hour >= 0),
    CONSTRAINT chk_marketplace_bids_currency
        CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT chk_marketplace_bids_status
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
    CONSTRAINT chk_marketplace_bids_timestamps
        CHECK (
            updated_at >= created_at
            AND (expires_at IS NULL OR expires_at > created_at)
        )
);

CREATE TABLE IF NOT EXISTS marketplace.reservations (
    reservation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    workload_id UUID,
    bid_id UUID REFERENCES marketplace.bids(bid_id) ON DELETE SET NULL,
    provider_id UUID NOT NULL,
    cluster_id UUID,
    gpu_id UUID,
    gpu_count INTEGER NOT NULL DEFAULT 1,
    agreed_price_per_gpu_hour NUMERIC(20, 8) NOT NULL DEFAULT 0,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(128),
    reserved_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ,
    released_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_marketplace_reservations_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key),
    CONSTRAINT chk_marketplace_reservations_gpu_count
        CHECK (gpu_count > 0),
    CONSTRAINT chk_marketplace_reservations_price
        CHECK (agreed_price_per_gpu_hour >= 0),
    CONSTRAINT chk_marketplace_reservations_currency
        CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT chk_marketplace_reservations_status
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
    CONSTRAINT chk_marketplace_reservations_timestamps
        CHECK (
            updated_at >= created_at
            AND (expires_at IS NULL OR expires_at >= reserved_at)
            AND (released_at IS NULL OR released_at >= reserved_at)
        )
);

CREATE INDEX IF NOT EXISTS idx_marketplace_auctions_active
    ON marketplace.auctions(ends_at)
    WHERE status IN ('SCHEDULED', 'RUNNING');

CREATE INDEX IF NOT EXISTS idx_marketplace_bids_tenant_status
    ON marketplace.bids(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_marketplace_bids_model_price
    ON marketplace.bids(gpu_model, maximum_price_per_gpu_hour DESC)
    WHERE status IN ('PENDING', 'ACTIVE');

CREATE INDEX IF NOT EXISTS idx_marketplace_reservations_tenant_status
    ON marketplace.reservations(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_marketplace_reservations_provider_status
    ON marketplace.reservations(provider_id, status);