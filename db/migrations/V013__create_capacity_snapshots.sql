CREATE TABLE IF NOT EXISTS public.capacity_snapshots (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  provider_id UUID NOT NULL,
  cluster_id UUID,
  node_id UUID,
  region_id UUID REFERENCES public.regions (id) ON DELETE SET NULL,
  availability_zone_id UUID REFERENCES public.availability_zones (id) ON DELETE SET NULL,
  gpu_model VARCHAR(128) NOT NULL,
  total_gpus INTEGER NOT NULL DEFAULT 0 CHECK (total_gpus >= 0),
  available_gpus INTEGER NOT NULL DEFAULT 0 CHECK (available_gpus >= 0),
  reserved_gpus INTEGER NOT NULL DEFAULT 0 CHECK (reserved_gpus >= 0),
  quarantined_gpus INTEGER NOT NULL DEFAULT 0 CHECK (quarantined_gpus >= 0),
  total_gpu_memory_mib BIGINT NOT NULL DEFAULT 0 CHECK (total_gpu_memory_mib >= 0),
  available_gpu_memory_mib BIGINT NOT NULL DEFAULT 0 CHECK (available_gpu_memory_mib >= 0),
  avg_gpu_utilization_pct NUMERIC(5, 2) CHECK (avg_gpu_utilization_pct IS NULL OR (avg_gpu_utilization_pct >= 0 AND avg_gpu_utilization_pct <= 100)),
  spot_hourly_price_micros BIGINT CHECK (spot_hourly_price_micros IS NULL OR spot_hourly_price_micros >= 0),
  on_demand_hourly_price_micros BIGINT CHECK (on_demand_hourly_price_micros IS NULL OR on_demand_hourly_price_micros >= 0),
  captured_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_capacity_snapshots_provider_captured
  ON public.capacity_snapshots (provider_id, captured_at DESC);
CREATE INDEX IF NOT EXISTS idx_capacity_snapshots_gpu_model_captured
  ON public.capacity_snapshots (gpu_model, captured_at DESC);
CREATE INDEX IF NOT EXISTS idx_capacity_snapshots_region_captured
  ON public.capacity_snapshots (region_id, captured_at DESC);
CREATE INDEX IF NOT EXISTS idx_capacity_snapshots_node_captured
  ON public.capacity_snapshots (node_id, captured_at DESC);