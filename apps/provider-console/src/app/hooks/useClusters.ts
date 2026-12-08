import { useCallback, useEffect, useState } from "react";
import { createCluster, listClusters } from "../services/clusters";
import type { Cluster, CreateClusterRequest } from "../types/cluster";

export function useClusters() {
  const [clusters, setClusters] = useState<Cluster[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setClusters(await listClusters());
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load clusters");
    } finally {
      setLoading(false);
    }
  }, []);

  const create = useCallback(async (input: CreateClusterRequest) => {
    const cluster = await createCluster(input);
    setClusters((current) => [cluster, ...current]);
    return cluster;
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  return { clusters, loading, error, refresh, create };
}