import { useCallback, useEffect, useState } from "react";
import type { BillingSummary, Invoice, UsageRecord } from "../types/billing";
import * as billingApi from "../services/billing";

export function useBilling() {
  const [summary, setSummary] = useState<BillingSummary | null>(null);
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [usage, setUsage] = useState<UsageRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [nextSummary, nextInvoices, nextUsage] = await Promise.all([
        billingApi.getBillingSummary(),
        billingApi.listInvoices(),
        billingApi.listUsage(),
      ]);
      setSummary(nextSummary);
      setInvoices(nextInvoices);
      setUsage(nextUsage);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load billing data.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  return { summary, invoices, usage, loading, error, refresh };
}