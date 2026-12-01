CREATE TABLE IF NOT EXISTS public.regions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code VARCHAR(64) NOT NULL UNIQUE,
  display_name VARCHAR(128) NOT NULL,
  geo_zone VARCHAR(64) NOT NULL,
  latency_tier VARCHAR(32) NOT NULL DEFAULT 'tier-1',
  spot_enabled BOOLEAN NOT NULL DEFAULT TRUE,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.availability_zones (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  region_id UUID NOT NULL REFERENCES public.regions (id) ON DELETE CASCADE,
  code VARCHAR(64) NOT NULL UNIQUE,
  display_name VARCHAR(128) NOT NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_regions_geo_zone ON public.regions (geo_zone);
CREATE INDEX IF NOT EXISTS idx_regions_active ON public.regions (is_active);
CREATE INDEX IF NOT EXISTS idx_availability_zones_region_id ON public.availability_zones (region_id);
CREATE INDEX IF NOT EXISTS idx_availability_zones_active ON public.availability_zones (is_active);