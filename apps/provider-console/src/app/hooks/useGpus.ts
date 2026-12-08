import { useCallback, useEffect, useState } from "react";
import { listGpus } from "../services/gpus";
import type { Gpu } from "../types/gpu";

export function useGpus(clusterId?: string) {
  const [gpus, setGpus] = useState<Gpu[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setGpus(await listGpus(clusterId));
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load GPUs");
    } finally {
      setLoading(false);
    }
  }, [clusterId]);

  useEffect(() => { void refresh(); }, [refresh]);

  return { gpus, loading, error, refresh };
}