CREATE TABLE IF NOT EXISTS gpu_allocations (
    allocation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gpu_id UUID NOT NULL REFERENCES gpus(gpu_id),
    tenant_id UUID NOT NULL REFERENCES tenants(tenant_id),
    workload_id UUID NOT NULL,
    placement_id UUID,
    allocation_type VARCHAR(32) NOT NULL DEFAULT 'EXCLUSIVE',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    allocated_memory_mib BIGINT NOT NULL DEFAULT 0,
    allocated_compute_milli BIGINT NOT NULL DEFAULT 0,
    allocated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    released_at TIMESTAMPTZ,

    CONSTRAINT chk_gpu_alloc_type
        CHECK (allocation_type IN ('EXCLUSIVE', 'SHARED')),

    CONSTRAINT chk_gpu_alloc_status
        CHECK (status IN ('RESERVED', 'ACTIVE', 'RELEASED', 'FAILED')),

    CONSTRAINT chk_gpu_alloc_memory
        CHECK (allocated_memory_mib >= 0),

    CONSTRAINT chk_gpu_alloc_compute
        CHECK (allocated_compute_milli >= 0)
);

CREATE INDEX IF NOT EXISTS idx_gpu_allocations_gpu_status
    ON gpu_allocations(gpu_id, status);

CREATE INDEX IF NOT EXISTS idx_gpu_allocations_workload
    ON gpu_allocations(workload_id);

CREATE INDEX IF NOT EXISTS idx_gpu_allocations_tenant
    ON gpu_allocations(tenant_id);