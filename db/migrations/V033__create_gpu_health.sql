CREATE TABLE IF NOT EXISTS gpu_health (
    gpu_health_id UUID NOT NULL DEFAULT gen_random_uuid(),
    gpu_id UUID NOT NULL REFERENCES gpus(gpu_id) ON DELETE CASCADE,
    health_status VARCHAR(32) NOT NULL,
    health_score NUMERIC(8,6),
    utilization_percent NUMERIC(6,3),
    memory_utilization_percent NUMERIC(6,3),
    temperature_celsius NUMERIC(8,3),
    power_watts NUMERIC(10,3),
    ecc_errors BIGINT NOT NULL DEFAULT 0,
    xid_errors BIGINT NOT NULL DEFAULT 0,
    diagnostics JSONB NOT NULL DEFAULT '{}'::jsonb,
    observed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (gpu_health_id),

    CONSTRAINT chk_gpu_health_status
        CHECK (health_status IN (
            'HEALTHY',
            'DEGRADED',
            'UNHEALTHY',
            'UNKNOWN'
        )),

    CONSTRAINT chk_gpu_health_score
        CHECK (
            health_score IS NULL
            OR (health_score >= 0 AND health_score <= 1)
        ),

    CONSTRAINT chk_gpu_health_utilization
        CHECK (
            utilization_percent IS NULL
            OR (utilization_percent >= 0 AND utilization_percent <= 100)
        )
);

CREATE INDEX IF NOT EXISTS idx_gpu_health_gpu_time
    ON gpu_health(gpu_id, observed_at DESC);

CREATE INDEX IF NOT EXISTS idx_gpu_health_status_time
    ON gpu_health(health_status, observed_at DESC);