CREATE TABLE IF NOT EXISTS public.ledger_entries (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  account_id UUID NOT NULL,
  tenant_id UUID,
  entry_type VARCHAR(16) NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
  amount_micros BIGINT NOT NULL CHECK (amount_micros > 0),
  balance_after_micros BIGINT NOT NULL,
  currency VARCHAR(8) NOT NULL DEFAULT 'USD',
  transaction_group_id UUID NOT NULL,
  reference_type VARCHAR(64) NOT NULL,
  reference_id UUID,
  description TEXT,
  idempotency_key VARCHAR(128),
  metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
  posted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT uq_ledger_entries_idempotency UNIQUE (idempotency_key)
);

CREATE INDEX IF NOT EXISTS idx_ledger_entries_account_posted
  ON public.ledger_entries (account_id, posted_at DESC);
CREATE INDEX IF NOT EXISTS idx_ledger_entries_tenant_posted
  ON public.ledger_entries (tenant_id, posted_at DESC) WHERE tenant_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_ledger_entries_tx_group
  ON public.ledger_entries (transaction_group_id);
CREATE INDEX IF NOT EXISTS idx_ledger_entries_reference
  ON public.ledger_entries (reference_type, reference_id);