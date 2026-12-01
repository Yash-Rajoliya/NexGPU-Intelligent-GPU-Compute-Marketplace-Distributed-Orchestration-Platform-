CREATE TABLE IF NOT EXISTS providers (
    provider_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_key VARCHAR(128) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    trust_level VARCHAR(32) NOT NULL DEFAULT 'STANDARD',
    endpoint VARCHAR(2048),
    region VARCHAR(128),
    capabilities JSONB NOT NULL DEFAULT '{}'::jsonb,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    last_heartbeat_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_providers_status
        CHECK (status IN (
            'REGISTERING',
            'ACTIVE',
            'DEGRADED',
            'OFFLINE',
            'SUSPENDED',
            'DECOMMISSIONED'
        )),

    CONSTRAINT chk_providers_trust_level
        CHECK (trust_level IN (
            'UNTRUSTED',
            'STANDARD',
            'TRUSTED',
            'VERIFIED'
        )),

    CONSTRAINT chk_providers_updated_after_created
        CHECK (updated_at >= created_at)
);

CREATE INDEX IF NOT EXISTS idx_providers_status
    ON providers(status);

CREATE INDEX IF NOT EXISTS idx_providers_region_status
    ON providers(region, status);

CREATE INDEX IF NOT EXISTS idx_providers_heartbeat
    ON providers(last_heartbeat_at);