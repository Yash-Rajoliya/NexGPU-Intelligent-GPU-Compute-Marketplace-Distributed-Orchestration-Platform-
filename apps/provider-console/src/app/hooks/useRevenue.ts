import { useCallback, useEffect, useState } from "react";
import { getRevenue } from "../services/revenue";
import type { RevenueSummary } from "../types/revenue";

export function useRevenue(from?: string, to?: string) {
  const [revenue, setRevenue] = useState<RevenueSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setRevenue(await getRevenue(from, to));
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load revenue");
    } finally {
      setLoading(false);
    }
  }, [from, to]);

  useEffect(() => { void refresh(); }, [refresh]);

  return { revenue, loading, error, refresh };
}