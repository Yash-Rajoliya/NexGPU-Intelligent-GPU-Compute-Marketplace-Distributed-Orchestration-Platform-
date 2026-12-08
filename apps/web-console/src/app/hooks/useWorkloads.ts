import { useCallback, useEffect, useRef, useState } from "react";
import { useApp } from "../providers";
import { ApiError } from "../services/api";
import * as workloadsApi from "../services/workloads";
import type { CreateWorkloadRequest, Workload } from "../types/workload";

export function useWorkloads() {
  const { accessToken, clearSession } = useApp();
  const [workloads, setWorkloads] = useState<Workload[]>([]);
  const [loading, setLoading] = useState<boolean>(Boolean(accessToken));
  const [error, setError] = useState<string | null>(null);
  const requestSeqRef = useRef(0);
  const abortRef = useRef<AbortController | null>(null);

  const refresh = useCallback(async () => {
    if (!accessToken) {
      abortRef.current?.abort();
      setWorkloads([]);
      setLoading(false);
      setError(null);
      return;
    }

    abortRef.current?.abort();
    const controller = new AbortController();
    abortRef.current = controller;
    const seq = ++requestSeqRef.current;

    setLoading(true);
    setError(null);

    try {
      const items = await workloadsApi.listWorkloads(accessToken, controller.signal);
      if (seq !== requestSeqRef.current || controller.signal.aborted) return;
      setWorkloads(items);
    } catch (err) {
      if (seq !== requestSeqRef.current || controller.signal.aborted) return;
      if (err instanceof ApiError && err.isUnauthorized) {
        clearSession();
        setError("Session expired while loading workloads.");
        return;
      }
      setError(err instanceof Error ? err.message : "Unable to load workloads.");
    } finally {
      if (seq === requestSeqRef.current) {
        setLoading(false);
      }
    }
  }, [accessToken, clearSession]);

  useEffect(() => {
    void refresh();
    return () => {
      abortRef.current?.abort();
    };
  }, [refresh]);

  const create = useCallback(
    async (request: CreateWorkloadRequest) => {
      setError(null);
      try {
        const created = await workloadsApi.createWorkload(request, accessToken);
        setWorkloads((current) => [created, ...current.filter((w) => w.id !== created.id)]);
        return created;
      } catch (err) {
        if (err instanceof ApiError && err.isUnauthorized) {
          clearSession();
        }
        const message =
          err instanceof Error ? err.message : "Unable to create workload.";
        setError(message);
        throw err;
      }
    },
    [accessToken, clearSession],
  );

  const cancel = useCallback(
    async (id: string) => {
      setError(null);
      try {
        const updated = await workloadsApi.cancelWorkload(id, accessToken);
        setWorkloads((current) =>
          current.map((item) => (item.id === id ? updated : item)),
        );
        return updated;
      } catch (err) {
        if (err instanceof ApiError && err.isUnauthorized) {
          clearSession();
        }
        const message =
          err instanceof Error ? err.message : "Unable to cancel workload.";
        setError(message);
        throw err;
      }
    },
    [accessToken, clearSession],
  );

  return { workloads, loading, error, refresh, create, cancel };
}