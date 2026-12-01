CREATE TABLE IF NOT EXISTS workload_resources (
    workload_resource_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    workload_id UUID NOT NULL REFERENCES workloads(workload_id) ON DELETE CASCADE,
    cpu_milli BIGINT NOT NULL DEFAULT 0,
    memory_mib BIGINT NOT NULL DEFAULT 0,
    ephemeral_storage_mib BIGINT NOT NULL DEFAULT 0,
    gpu_memory_mib BIGINT NOT NULL DEFAULT 0,
    gpu_compute_milli BIGINT NOT NULL DEFAULT 0,
    gpu_count INTEGER NOT NULL DEFAULT 0,
    extended_resources JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_workload_resources_workload
        UNIQUE (workload_id),

    CONSTRAINT chk_workload_resources_nonnegative
        CHECK (
            cpu_milli >= 0
            AND memory_mib >= 0
            AND ephemeral_storage_mib >= 0
            AND gpu_memory_mib >= 0
            AND gpu_compute_milli >= 0
            AND gpu_count >= 0
        )
);

CREATE INDEX IF NOT EXISTS idx_workload_resources_gpu
    ON workload_resources(gpu_count, gpu_memory_mib);