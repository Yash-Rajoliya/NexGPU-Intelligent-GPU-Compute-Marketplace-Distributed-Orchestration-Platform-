CREATE TABLE IF NOT EXISTS capacity_reservations (
    reservation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    workload_id UUID NOT NULL REFERENCES workloads(workload_id),
    provider_id UUID NOT NULL REFERENCES providers(provider_id),
    cluster_id UUID NOT NULL REFERENCES clusters(cluster_id),
    gpu_count INTEGER NOT NULL,
    gpu_model VARCHAR(255),
    gpu_memory_mib BIGINT NOT NULL DEFAULT 0,
    cpu_milli BIGINT NOT NULL DEFAULT 0,
    memory_mib BIGINT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ NOT NULL,
    released_at TIMESTAMPTZ,

    CONSTRAINT chk_reservation_status
        CHECK (status IN (
            'PENDING',
            'ACTIVE',
            'EXPIRED',
            'RELEASED',
            'FAILED'
        )),

    CONSTRAINT chk_reservation_resources
        CHECK (
            gpu_count > 0
            AND gpu_memory_mib >= 0
            AND cpu_milli >= 0
            AND memory_mib >= 0
        ),

    CONSTRAINT chk_reservation_expiry
        CHECK (expires_at > created_at)
);

CREATE INDEX IF NOT EXISTS idx_reservations_cluster_status
    ON capacity_reservations(cluster_id, status);

CREATE INDEX IF NOT EXISTS idx_reservations_workload
    ON capacity_reservations(workload_id);

CREATE INDEX IF NOT EXISTS idx_reservations_expiry
    ON capacity_reservations(status, expires_at);