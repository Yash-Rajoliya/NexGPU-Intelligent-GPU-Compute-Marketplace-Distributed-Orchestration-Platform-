import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import * as clustersService from "../services/clusters";
import type { ProviderCluster } from "../services/clusters";
import { providerStore } from "../store/providerStore";
import {
  ClusterHealth,
  deriveEffectiveClusterHealth,
  type ClusterHealthSummary,
} from "../components/clusters/ClusterHealth";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function HealthPage() {
  const [clusters, setClusters] = useState<ProviderCluster[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [autoRefreshSec, setAutoRefreshSec] = useState<number>(15);
  const seqRef = useRef(0);
  const abortRef = useRef<AbortController | null>(null);

  const refreshHealth = useCallback(async () => {
    abortRef.current?.abort();
    const controller = new AbortController();
    abortRef.current = controller;
    const seq = ++seqRef.current;

    setLoading((prev) => (clusters.length === 0 ? true : prev));
    setError(null);

    try {
      const token = providerStore.getState().session?.accessToken;
      const items = await clustersService.listClusters(
        undefined,
        token,
        controller.signal,
      );
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setClusters(items);
      providerStore.markSynced();
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error
          ? err.message
          : "Unable to load cluster health telemetry.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
  }, [clusters.length]);

  useEffect(() => {
    void refreshHealth();
    return () => {
      abortRef.current?.abort();
    };
  }, [refreshHealth]);

  useEffect(() => {
    if (!autoRefreshSec || autoRefreshSec <= 0) return;
    const timer = window.setInterval(() => {
      void refreshHealth();
    }, autoRefreshSec * 1000);
    return () => window.clearInterval(timer);
  }, [autoRefreshSec, refreshHealth]);

  const summaries: ClusterHealthSummary[] = useMemo(() => {
    return clusters.map((c) => ({
      clusterId: c.id,
      clusterName: c.name,
      region: c.region,
      status: c.status,
      healthyNodes: c.healthyNodes,
      totalNodes: c.totalNodes,
      healthyGpus: c.healthyGpus,
      totalGpus: c.totalGpus,
      avgGpuTempC: c.avgGpuTempC,
      heartbeatLagMs: c.heartbeatLagMs,
    }));
  }, [clusters]);

  const degradedOrUnhealthyCount = useMemo(() => {
    return summaries.filter((s) => {
      const effective = deriveEffectiveClusterHealth(s);
      return effective !== "HEALTHY";
    }).length;
  }, [summaries]);

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Hardware & cluster health
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Live diagnostics for node heartbeats, GPU thermal thresholds, and cluster readiness ({degradedOrUnhealthyCount} requiring attention).
          </p>
        </div>

        <div className="flex items-center gap-2">
          <select
            aria-label="Telemetry refresh interval"
            value={String(autoRefreshSec)}
            onChange={(e) => setAutoRefreshSec(Number(e.target.value))}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="0">Manual refresh</option>
            <option value="10">Every 10s</option>
            <option value="15">Every 15s</option>
            <option value="30">Every 30s</option>
          </select>
          <button
            type="button"
            onClick={() => void refreshHealth()}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh now
          </button>
        </div>
      </div>

      {error && (
        <ErrorState message={error} onRetry={() => void refreshHealth()} />
      )}

      {loading && !summaries.length ? (
        <Loading label="Loading cluster telemetry…" rows={3} />
      ) : (
        <ClusterHealth clusters={summaries} />
      )}
    </div>
  );
}