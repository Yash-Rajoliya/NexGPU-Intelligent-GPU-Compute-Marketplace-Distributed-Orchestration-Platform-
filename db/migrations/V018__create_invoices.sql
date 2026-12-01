CREATE TABLE IF NOT EXISTS public.invoices (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  invoice_number VARCHAR(64) NOT NULL UNIQUE,
  tenant_id UUID NOT NULL,
  billing_period_start TIMESTAMPTZ NOT NULL,
  billing_period_end TIMESTAMPTZ NOT NULL,
  currency VARCHAR(8) NOT NULL DEFAULT 'USD',
  subtotal_micros BIGINT NOT NULL DEFAULT 0 CHECK (subtotal_micros >= 0),
  tax_micros BIGINT NOT NULL DEFAULT 0 CHECK (tax_micros >= 0),
  discount_micros BIGINT NOT NULL DEFAULT 0 CHECK (discount_micros >= 0),
  total_micros BIGINT NOT NULL DEFAULT 0 CHECK (total_micros >= 0),
  amount_paid_micros BIGINT NOT NULL DEFAULT 0 CHECK (amount_paid_micros >= 0),
  status VARCHAR(32) NOT NULL DEFAULT 'DRAFT'
    CHECK (status IN ('DRAFT', 'ISSUED', 'PAID', 'PARTIALLY_PAID', 'OVERDUE', 'VOID', 'FAILED')),
  issued_at TIMESTAMPTZ,
  due_at TIMESTAMPTZ,
  paid_at TIMESTAMPTZ,
  idempotency_key VARCHAR(128),
  metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_invoices_period CHECK (billing_period_end >= billing_period_start),
  CONSTRAINT uq_invoices_tenant_idempotency UNIQUE (tenant_id, idempotency_key)
);

CREATE TABLE IF NOT EXISTS public.invoice_line_items (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  invoice_id UUID NOT NULL REFERENCES public.invoices (id) ON DELETE CASCADE,
  reservation_id UUID REFERENCES public.reservations (id) ON DELETE SET NULL,
  workload_id UUID,
  description TEXT NOT NULL,
  quantity NUMERIC(18, 6) NOT NULL DEFAULT 1 CHECK (quantity >= 0),
  unit_price_micros BIGINT NOT NULL DEFAULT 0 CHECK (unit_price_micros >= 0),
  amount_micros BIGINT NOT NULL DEFAULT 0 CHECK (amount_micros >= 0),
  usage_start TIMESTAMPTZ,
  usage_end TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_invoices_tenant_status ON public.invoices (tenant_id, status);
CREATE INDEX IF NOT EXISTS idx_invoices_period ON public.invoices (billing_period_start, billing_period_end);
CREATE INDEX IF NOT EXISTS idx_invoices_due_at ON public.invoices (due_at) WHERE due_at IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_invoice_line_items_invoice_id ON public.invoice_line_items (invoice_id);
CREATE INDEX IF NOT EXISTS idx_invoice_line_items_reservation_id ON public.invoice_line_items (reservation_id);