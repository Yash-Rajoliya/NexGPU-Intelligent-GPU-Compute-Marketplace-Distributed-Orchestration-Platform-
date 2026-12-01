CREATE TABLE IF NOT EXISTS marketplace_bids (
    bid_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auction_id UUID NOT NULL,
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    workload_id UUID REFERENCES workloads(workload_id),
    provider_id UUID REFERENCES providers(provider_id),
    listing_id UUID,
    gpu_count INTEGER NOT NULL,
    maximum_price_per_gpu_hour NUMERIC(20,8) NOT NULL,
    currency CHAR(3) NOT NULL,
    requested_duration_minutes INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    constraints JSONB NOT NULL DEFAULT '{}'::jsonb,
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ,

    CONSTRAINT chk_bid_status
        CHECK (status IN (
            'PENDING',
            'ACCEPTED',
            'REJECTED',
            'WITHDRAWN',
            'EXPIRED',
            'OUTBID',
            'CANCELLED'
        )),

    CONSTRAINT chk_bid_gpu_count
        CHECK (gpu_count > 0),

    CONSTRAINT chk_bid_price
        CHECK (maximum_price_per_gpu_hour >= 0),

    CONSTRAINT chk_bid_duration
        CHECK (requested_duration_minutes > 0),

    CONSTRAINT chk_bid_currency
        CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX IF NOT EXISTS idx_bids_auction_status
    ON marketplace_bids(auction_id, status);

CREATE INDEX IF NOT EXISTS idx_bids_tenant_created
    ON marketplace_bids(tenant_id, submitted_at DESC);

CREATE INDEX IF NOT EXISTS idx_bids_workload
    ON marketplace_bids(workload_id)
    WHERE workload_id IS NOT NULL;