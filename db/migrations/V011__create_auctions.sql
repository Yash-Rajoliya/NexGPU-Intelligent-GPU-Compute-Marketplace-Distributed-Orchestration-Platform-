CREATE TABLE IF NOT EXISTS auctions (
    auction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES providers(provider_id),
    listing_id UUID,
    gpu_model VARCHAR(255) NOT NULL,
    gpu_count INTEGER NOT NULL,
    starting_price_per_gpu_hour NUMERIC(20,8) NOT NULL,
    reserve_price_per_gpu_hour NUMERIC(20,8),
    clearing_price_per_gpu_hour NUMERIC(20,8),
    currency CHAR(3) NOT NULL,
    strategy VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ,

    CONSTRAINT chk_auction_strategy
        CHECK (strategy IN (
            'HIGHEST_BID',
            'SECOND_PRICE',
            'SEALED_BID'
        )),

    CONSTRAINT chk_auction_status
        CHECK (status IN (
            'DRAFT',
            'SCHEDULED',
            'RUNNING',
            'SETTLING',
            'COMPLETED',
            'CANCELLED'
        )),

    CONSTRAINT chk_auction_gpu_count
        CHECK (gpu_count > 0),

    CONSTRAINT chk_auction_time
        CHECK (ends_at > starts_at),

    CONSTRAINT chk_auction_price
        CHECK (starting_price_per_gpu_hour >= 0)
);

CREATE INDEX IF NOT EXISTS idx_auctions_status_window
    ON auctions(status, starts_at, ends_at);

CREATE INDEX IF NOT EXISTS idx_auctions_provider
    ON auctions(provider_id, status);