CREATE TABLE IF NOT EXISTS public.reservations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  bid_id UUID REFERENCES public.bids (id) ON DELETE SET NULL,
  tenant_id UUID NOT NULL,
  workload_id UUID,
  provider_id UUID NOT NULL,
  cluster_id UUID,
  node_id UUID,
  region_id UUID REFERENCES public.regions (id) ON DELETE SET NULL,
  availability_zone_id UUID REFERENCES public.availability_zones (id) ON DELETE SET NULL,
  gpu_model VARCHAR(128) NOT NULL,
  gpu_count INTEGER NOT NULL CHECK (gpu_count > 0),
  allocated_memory_mib BIGINT NOT NULL DEFAULT 0 CHECK (allocated_memory_mib >= 0),
  allocated_cpu_milli BIGINT NOT NULL DEFAULT 0 CHECK (allocated_cpu_milli >= 0),
  allocated_ram_mib BIGINT NOT NULL DEFAULT 0 CHECK (allocated_ram_mib >= 0),
  agreed_hourly_price_micros BIGINT NOT NULL CHECK (agreed_hourly_price_micros >= 0),
  currency VARCHAR(8) NOT NULL DEFAULT 'USD',
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING'
    CHECK (status IN ('PENDING', 'RESERVED', 'COMMITTED', 'ACTIVE', 'RELEASED', 'EXPIRED', 'FAILED', 'CANCELLED')),
  release_reason TEXT,
  idempotency_key VARCHAR(128),
  reserved_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  committed_at TIMESTAMPTZ,
  expires_at TIMESTAMPTZ,
  released_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT uq_reservations_tenant_idempotency UNIQUE (tenant_id, idempotency_key)
);

CREATE INDEX IF NOT EXISTS idx_reservations_bid_id ON public.reservations (bid_id);
CREATE INDEX IF NOT EXISTS idx_reservations_tenant_status ON public.reservations (tenant_id, status);
CREATE INDEX IF NOT EXISTS idx_reservations_workload_id ON public.reservations (workload_id);
CREATE INDEX IF NOT EXISTS idx_reservations_provider_status ON public.reservations (provider_id, status);
CREATE INDEX IF NOT EXISTS idx_reservations_node_id ON public.reservations (node_id);
CREATE INDEX IF NOT EXISTS idx_reservations_expires_at ON public.reservations (expires_at) WHERE expires_at IS NOT NULL;