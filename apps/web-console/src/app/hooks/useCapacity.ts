import { useCallback, useEffect, useState } from "react";
import type { CapacitySummary, Cluster } from "../types/capacity";
import * as capacityApi from "../services/capacity";

export function useCapacity() {
  const [summary, setSummary] = useState<CapacitySummary | null>(null);
  const [clusters, setClusters] = useState<Cluster[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [nextSummary, nextClusters] = await Promise.all([
        capacityApi.getCapacitySummary(),
        capacityApi.listClusters(),
      ]);
      setSummary(nextSummary);
      setClusters(nextClusters);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load capacity.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  return { summary, clusters, loading, error, refresh };
}