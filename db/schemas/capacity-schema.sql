CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE SCHEMA IF NOT EXISTS capacity;

CREATE TABLE IF NOT EXISTS capacity.providers (
    provider_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_key VARCHAR(128) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    trust_level VARCHAR(32) NOT NULL DEFAULT 'STANDARD',
    endpoint VARCHAR(2048),
    region_code VARCHAR(64),
    capabilities JSONB NOT NULL DEFAULT '{}'::jsonb,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    last_heartbeat_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_capacity_providers_status
        CHECK (status IN ('REGISTERING', 'ACTIVE', 'DEGRADED', 'OFFLINE', 'SUSPENDED', 'DECOMMISSIONED')),
    CONSTRAINT chk_capacity_providers_trust_level
        CHECK (trust_level IN ('UNTRUSTED', 'STANDARD', 'TRUSTED', 'VERIFIED')),
    CONSTRAINT chk_capacity_providers_timestamps
        CHECK (updated_at >= created_at)
);

CREATE TABLE IF NOT EXISTS capacity.clusters (
    cluster_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES capacity.providers(provider_id) ON DELETE RESTRICT,
    cluster_key VARCHAR(128) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    region_code VARCHAR(64) NOT NULL,
    availability_zone_code VARCHAR(64),
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    total_gpu_count INTEGER NOT NULL DEFAULT 0,
    available_gpu_count INTEGER NOT NULL DEFAULT 0,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_capacity_clusters_status
        CHECK (status IN ('PROVISIONING', 'ACTIVE', 'DEGRADED', 'DRAINING', 'OFFLINE', 'DECOMMISSIONED')),
    CONSTRAINT chk_capacity_clusters_gpu_counts
        CHECK (
            total_gpu_count >= 0
            AND available_gpu_count >= 0
            AND available_gpu_count <= total_gpu_count
        ),
    CONSTRAINT chk_capacity_clusters_timestamps
        CHECK (updated_at >= created_at)
);

CREATE TABLE IF NOT EXISTS capacity.gpus (
    gpu_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES capacity.providers(provider_id) ON DELETE RESTRICT,
    cluster_id UUID NOT NULL REFERENCES capacity.clusters(cluster_id) ON DELETE RESTRICT,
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

    CONSTRAINT uq_capacity_gpus_cluster_node_index
        UNIQUE (cluster_id, node_id, gpu_index),
    CONSTRAINT chk_capacity_gpus_index
        CHECK (gpu_index >= 0),
    CONSTRAINT chk_capacity_gpus_memory
        CHECK (memory_mib > 0),
    CONSTRAINT chk_capacity_gpus_bandwidth
        CHECK (memory_bandwidth_gbps IS NULL OR memory_bandwidth_gbps > 0),
    CONSTRAINT chk_capacity_gpus_compute
        CHECK (compute_milli > 0),
    CONSTRAINT chk_capacity_gpus_status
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
    CONSTRAINT chk_capacity_gpus_health
        CHECK (health_status IN ('HEALTHY', 'DEGRADED', 'UNHEALTHY', 'UNKNOWN')),
    CONSTRAINT chk_capacity_gpus_timestamps
        CHECK (updated_at >= registered_at)
);

CREATE TABLE IF NOT EXISTS capacity.snapshots (
    snapshot_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES capacity.providers(provider_id) ON DELETE CASCADE,
    cluster_id UUID REFERENCES capacity.clusters(cluster_id) ON DELETE CASCADE,
    gpu_model VARCHAR(255) NOT NULL,
    total_gpus INTEGER NOT NULL DEFAULT 0,
    available_gpus INTEGER NOT NULL DEFAULT 0,
    reserved_gpus INTEGER NOT NULL DEFAULT 0,
    quarantined_gpus INTEGER NOT NULL DEFAULT 0,
    avg_gpu_utilization_pct NUMERIC(5, 2),
    spot_hourly_price NUMERIC(20, 8),
    on_demand_hourly_price NUMERIC(20, 8),
    captured_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_capacity_snapshots_counts
        CHECK (
            total_gpus >= 0
            AND available_gpus >= 0
            AND reserved_gpus >= 0
            AND quarantined_gpus >= 0
        ),
    CONSTRAINT chk_capacity_snapshots_utilization
        CHECK (avg_gpu_utilization_pct IS NULL OR (avg_gpu_utilization_pct >= 0 AND avg_gpu_utilization_pct <= 100)),
    CONSTRAINT chk_capacity_snapshots_spot_price
        CHECK (spot_hourly_price IS NULL OR spot_hourly_price >= 0),
    CONSTRAINT chk_capacity_snapshots_on_demand_price
        CHECK (on_demand_hourly_price IS NULL OR on_demand_hourly_price >= 0)
);

CREATE INDEX IF NOT EXISTS idx_capacity_clusters_schedulable
    ON capacity.clusters(region_code, status, available_gpu_count)
    WHERE status IN ('ACTIVE', 'DEGRADED') AND available_gpu_count > 0;

CREATE INDEX IF NOT EXISTS idx_capacity_gpus_schedulable
    ON capacity.gpus(cluster_id, model, memory_mib)
    WHERE status = 'AVAILABLE' AND health_status IN ('HEALTHY', 'DEGRADED');

CREATE INDEX IF NOT EXISTS idx_capacity_snapshots_provider_time
    ON capacity.snapshots(provider_id, captured_at DESC);

CREATE INDEX IF NOT EXISTS idx_capacity_snapshots_model_time
    ON capacity.snapshots(gpu_model, captured_at DESC);