CREATE TABLE IF NOT EXISTS public.bids (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  tenant_id UUID NOT NULL,
  user_id UUID,
  workload_id UUID,
  region_id UUID REFERENCES public.regions (id) ON DELETE SET NULL,
  availability_zone_id UUID REFERENCES public.availability_zones (id) ON DELETE SET NULL,
  gpu_model VARCHAR(128) NOT NULL,
  gpu_count INTEGER NOT NULL CHECK (gpu_count > 0),
  min_gpu_memory_mib BIGINT NOT NULL DEFAULT 0 CHECK (min_gpu_memory_mib >= 0),
  pricing_mode VARCHAR(32) NOT NULL DEFAULT 'SPOT'
    CHECK (pricing_mode IN ('SPOT', 'ON_DEMAND', 'RESERVED')),
  auction_mechanism VARCHAR(64) NOT NULL DEFAULT 'CONTINUOUS_DOUBLE_AUCTION',
  max_hourly_price_micros BIGINT NOT NULL CHECK (max_hourly_price_micros > 0),
  currency VARCHAR(8) NOT NULL DEFAULT 'USD',
  lease_duration_seconds INTEGER CHECK (lease_duration_seconds IS NULL OR lease_duration_seconds > 0),
  allow_partial_fill BOOLEAN NOT NULL DEFAULT TRUE,
  filled_gpu_count INTEGER NOT NULL DEFAULT 0 CHECK (filled_gpu_count >= 0 AND filled_gpu_count <= gpu_count),
  priority INTEGER NOT NULL DEFAULT 100,
  status VARCHAR(32) NOT NULL DEFAULT 'OPEN'
    CHECK (status IN ('OPEN', 'PARTIALLY_FILLED', 'FILLED', 'CANCELLED', 'EXPIRED', 'REJECTED')),
  idempotency_key VARCHAR(128),
  expires_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT uq_bids_tenant_idempotency UNIQUE (tenant_id, idempotency_key)
);

CREATE INDEX IF NOT EXISTS idx_bids_tenant_status ON public.bids (tenant_id, status);
CREATE INDEX IF NOT EXISTS idx_bids_workload_id ON public.bids (workload_id);
CREATE INDEX IF NOT EXISTS idx_bids_gpu_model_status ON public.bids (gpu_model, status);
CREATE INDEX IF NOT EXISTS idx_bids_region_id ON public.bids (region_id);
CREATE INDEX IF NOT EXISTS idx_bids_expires_at ON public.bids (expires_at) WHERE expires_at IS NOT NULL;