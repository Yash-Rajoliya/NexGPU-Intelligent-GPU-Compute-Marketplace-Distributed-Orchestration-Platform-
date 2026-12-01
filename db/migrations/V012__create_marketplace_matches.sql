CREATE TABLE IF NOT EXISTS marketplace_matches (
    match_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    provider_id UUID NOT NULL REFERENCES providers(provider_id),
    listing_id UUID,
    auction_id UUID REFERENCES auctions(auction_id),
    bid_id UUID REFERENCES marketplace_bids(bid_id),
    workload_id UUID REFERENCES workloads(workload_id),
    gpu_count INTEGER NOT NULL,
    price_per_gpu_hour NUMERIC(20,8) NOT NULL,
    currency CHAR(3) NOT NULL,
    duration_minutes INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'CREATED',
    matched_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ,

    CONSTRAINT chk_match_status
        CHECK (status IN (
            'CREATED',
            'RESERVED',
            'RUNNING',
            'COMPLETED',
            'CANCELLED',
            'FAILED'
        )),

    CONSTRAINT chk_match_gpu_count
        CHECK (gpu_count > 0)
);

CREATE INDEX IF NOT EXISTS idx_matches_tenant_status
    ON marketplace_matches(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_matches_provider_status
    ON marketplace_matches(provider_id, status);

CREATE INDEX IF NOT EXISTS idx_matches_workload
    ON marketplace_matches(workload_id);