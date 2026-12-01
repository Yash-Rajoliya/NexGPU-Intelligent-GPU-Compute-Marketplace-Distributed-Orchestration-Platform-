CREATE TABLE IF NOT EXISTS marketplace_settlements (
    settlement_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    match_id UUID NOT NULL REFERENCES marketplace_matches(match_id),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    provider_id UUID NOT NULL REFERENCES providers(provider_id),
    order_id UUID,
    gross_amount NUMERIC(20,8) NOT NULL,
    platform_fee NUMERIC(20,8) NOT NULL DEFAULT 0,
    provider_amount NUMERIC(20,8) NOT NULL,
    currency CHAR(3) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    settled_at TIMESTAMPTZ,

    CONSTRAINT chk_settlement_status
        CHECK (status IN (
            'PENDING',
            'PROCESSING',
            'SETTLED',
            'FAILED',
            'REVERSED'
        )),

    CONSTRAINT chk_settlement_amounts
        CHECK (
            gross_amount >= 0
            AND platform_fee >= 0
            AND provider_amount >= 0
            AND provider_amount + platform_fee <= gross_amount
        )
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_settlement_match
    ON marketplace_settlements(match_id);

CREATE INDEX IF NOT EXISTS idx_settlements_tenant_status
    ON marketplace_settlements(tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_settlements_provider_status
    ON marketplace_settlements(provider_id, status);