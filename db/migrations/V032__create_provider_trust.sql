CREATE TABLE IF NOT EXISTS provider_trust (
    provider_trust_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES providers(provider_id) ON DELETE CASCADE,
    trust_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    verification_method VARCHAR(128),
    certificate_fingerprint VARCHAR(512),
    attestation_type VARCHAR(128),
    attestation_reference VARCHAR(512),
    risk_score NUMERIC(8,6),
    verified_by UUID,
    verified_at TIMESTAMPTZ,
    expires_at TIMESTAMPTZ,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_provider_trust_provider
        UNIQUE (provider_id),

    CONSTRAINT chk_provider_trust_status
        CHECK (trust_status IN (
            'PENDING',
            'VERIFIED',
            'RESTRICTED',
            'REVOKED',
            'EXPIRED'
        )),

    CONSTRAINT chk_provider_risk_score
        CHECK (
            risk_score IS NULL
            OR (risk_score >= 0 AND risk_score <= 1)
        )
);

CREATE INDEX IF NOT EXISTS idx_provider_trust_status
    ON provider_trust(trust_status);

CREATE INDEX IF NOT EXISTS idx_provider_trust_expiry
    ON provider_trust(expires_at)
    WHERE expires_at IS NOT NULL;