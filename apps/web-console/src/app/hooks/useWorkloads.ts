import { useCallback, useEffect, useState } from "react";
import type { Workload, CreateWorkloadRequest } from "../types/workload";
import * as workloadsApi from "../services/workloads";

export function useWorkloads() {
  const [workloads, setWorkloads] = useState<Workload[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setWorkloads(await workloadsApi.listWorkloads());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load workloads.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  const create = useCallback(async (request: CreateWorkloadRequest) => {
    const created = await workloadsApi.createWorkload(request);
    setWorkloads((current) => [created, ...current]);
    return created;
  }, []);

  const cancel = useCallback(async (id: string) => {
    const updated = await workloadsApi.cancelWorkload(id);
    setWorkloads((current) => current.map((item) => item.id === id ? updated : item));
    return updated;
  }, []);

  return { workloads, loading, error, refresh, create, cancel };
}