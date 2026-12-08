import { useCallback, useEffect, useState } from "react";
import { listProviderWorkloads } from "../services/workloads";
import type { ProviderWorkload } from "../types/workload";

export function useWorkloads() {
  const [workloads, setWorkloads] = useState<ProviderWorkload[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setWorkloads(await listProviderWorkloads());
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load workloads");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  return { workloads, loading, error, refresh };
}