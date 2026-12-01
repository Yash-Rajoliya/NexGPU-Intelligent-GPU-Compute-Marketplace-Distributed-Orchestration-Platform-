CREATE TABLE IF NOT EXISTS gpus (
    gpu_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES providers(provider_id) ON DELETE RESTRICT,
    cluster_id UUID NOT NULL REFERENCES clusters(cluster_id) ON DELETE RESTRICT,
    node_id VARCHAR(255) NOT NULL,
    gpu_index INTEGER NOT NULL,
    vendor VARCHAR(128) NOT NULL,
    model VARCHAR(255) NOT NULL,
    architecture VARCHAR(128),
    memory_mib BIGINT NOT NULL,
    memory_bandwidth_gbps INTEGER,
    compute_milli BIGINT NOT NULL DEFAULT 1000,
    driver_version VARCHAR(128),
    cuda_version VARCHAR(128),
    status VARCHAR(32) NOT NULL DEFAULT 'REGISTERING',
    health_status VARCHAR(32) NOT NULL DEFAULT 'UNKNOWN',
    capabilities JSONB NOT NULL DEFAULT '{}'::jsonb,
    labels JSONB NOT NULL DEFAULT '{}'::jsonb,
    registered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_gpu_node_index
        UNIQUE (cluster_id, node_id, gpu_index),

    CONSTRAINT chk_gpu_index
        CHECK (gpu_index >= 0),

    CONSTRAINT chk_gpu_memory
        CHECK (memory_mib > 0),

    CONSTRAINT chk_gpu_bandwidth
        CHECK (memory_bandwidth_gbps IS NULL OR memory_bandwidth_gbps > 0),

    CONSTRAINT chk_gpu_compute
        CHECK (compute_milli > 0),

    CONSTRAINT chk_gpu_status
        CHECK (status IN (
            'REGISTERING',
            'AVAILABLE',
            'RESERVED',
            'ALLOCATED',
            'DRAINING',
            'MAINTENANCE',
            'UNAVAILABLE',
            'DECOMMISSIONED'
        )),

    CONSTRAINT chk_gpu_health
        CHECK (health_status IN (
            'HEALTHY',
            'DEGRADED',
            'UNHEALTHY',
            'UNKNOWN'
        )),

    CONSTRAINT chk_gpu_updated_after_registered
        CHECK (updated_at >= registered_at)
);

CREATE INDEX IF NOT EXISTS idx_gpus_cluster_status
    ON gpus(cluster_id, status);

CREATE INDEX IF NOT EXISTS idx_gpus_provider_status
    ON gpus(provider_id, status);

CREATE INDEX IF NOT EXISTS idx_gpus_model_status
    ON gpus(model, status);

CREATE INDEX IF NOT EXISTS idx_gpus_health
    ON gpus(health_status);