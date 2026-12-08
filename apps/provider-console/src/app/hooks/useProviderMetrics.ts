import { useCallback, useEffect, useState } from "react";
import { getProviderMetrics } from "../services/provider";
import type { ProviderMetrics } from "../types/provider";

export function useProviderMetrics(refreshIntervalMs = 30_000) {
  const [metrics, setMetrics] = useState<ProviderMetrics | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    try {
      setError(null);
      setMetrics(await getProviderMetrics());
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load metrics");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void refresh();
    const timer = window.setInterval(() => void refresh(), refreshIntervalMs);
    return () => window.clearInterval(timer);
  }, [refresh, refreshIntervalMs]);

  return { metrics, loading, error, refresh };
}