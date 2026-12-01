CREATE TABLE IF NOT EXISTS clusters (
    cluster_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES providers(provider_id),
    cluster_key VARCHAR(128) NOT NULL,
    name VARCHAR(255) NOT NULL,
    region VARCHAR(128) NOT NULL,
    availability_zone VARCHAR(128),
    status VARCHAR(32) NOT NULL DEFAULT 'REGISTERING',
    health_status VARCHAR(32) NOT NULL DEFAULT 'UNKNOWN',
    labels JSONB NOT NULL DEFAULT '{}'::jsonb,
    capabilities JSONB NOT NULL DEFAULT '{}'::jsonb,
    total_gpu_count INTEGER NOT NULL DEFAULT 0,
    available_gpu_count INTEGER NOT NULL DEFAULT 0,
    total_cpu_milli BIGINT NOT NULL DEFAULT 0,
    available_cpu_milli BIGINT NOT NULL DEFAULT 0,
    total_memory_mib BIGINT NOT NULL DEFAULT 0,
    available_memory_mib BIGINT NOT NULL DEFAULT 0,
    registered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_clusters_provider_key
        UNIQUE (provider_id, cluster_key),

    CONSTRAINT chk_clusters_status
        CHECK (status IN (
            'REGISTERING',
            'ACTIVE',
            'DEGRADED',
            'DRAINING',
            'MAINTENANCE',
            'OFFLINE',
            'DECOMMISSIONED'
        )),

    CONSTRAINT chk_clusters_health
        CHECK (health_status IN (
            'HEALTHY',
            'DEGRADED',
            'UNHEALTHY',
            'UNKNOWN'
        )),

    CONSTRAINT chk_clusters_gpu_counts
        CHECK (
            total_gpu_count >= 0
            AND available_gpu_count >= 0
            AND available_gpu_count <= total_gpu_count
        )
);

CREATE INDEX IF NOT EXISTS idx_clusters_provider_status
    ON clusters(provider_id, status);

CREATE INDEX IF NOT EXISTS idx_clusters_region_status
    ON clusters(region, status);

CREATE INDEX IF NOT EXISTS idx_clusters_health
    ON clusters(health_status);