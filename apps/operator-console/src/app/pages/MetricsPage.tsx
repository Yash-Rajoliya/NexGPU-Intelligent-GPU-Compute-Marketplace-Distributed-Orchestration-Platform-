import { useEffect, useState } from "react";
import {
  operatorErrorMessage,
  operatorRequest,
} from "../providers";

interface PlatformMetrics {
  totalProviders: number;
  activeProviders: number;
  totalClusters: number;
  onlineClusters: number;
  totalGpus: number;
  allocatedGpus: number;
  gpuUtilizationPercent: number;
  queuedWorkloads: number;
  runningWorkloads: number;
  failedWorkloads24h: number;
  openIncidents: number;
  requestRatePerSecond?: number;
  errorRatePercent?: number;
  p95LatencyMs?: number;
  collectedAt?: string;
}

const emptyMetrics: PlatformMetrics = {
  totalProviders: 0,
  activeProviders: 0,
  totalClusters: 0,
  onlineClusters: 0,
  totalGpus: 0,
  allocatedGpus: 0,
  gpuUtilizationPercent: 0,
  queuedWorkloads: 0,
  runningWorkloads: 0,
  failedWorkloads24h: 0,
  openIncidents: 0,
};

function MetricCard({
  label,
  value,
  detail,
}: {
  label: string;
  value: string | number;
  detail?: string;
}) {
  return (
    <article className="rounded-xl bg-white p-5 shadow-sm">
      <p className="text-sm text-slate-500">{label}</p>
      <p className="mt-2 text-3xl font-semibold tabular-nums">{value}</p>
      {detail && <p className="mt-2 text-xs text-slate-500">{detail}</p>}
    </article>
  );
}

export function MetricsPage() {
  const [metrics, setMetrics] = useState<PlatformMetrics>(emptyMetrics);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function loadMetrics(isRefresh = false) {
    if (isRefresh) setRefreshing(true);
    else setLoading(true);

    setError(null);

    try {
      const data = await operatorRequest<PlatformMetrics>(
        "/v1/operator/metrics",
      );
      setMetrics({ ...emptyMetrics, ...data });
    } catch (e) {
      setError(operatorErrorMessage(e));
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }

  useEffect(() => {
    void loadMetrics();
  }, []);

  const gpuUtilization = Number.isFinite(metrics.gpuUtilizationPercent)
    ? `${metrics.gpuUtilizationPercent.toFixed(1)}%`
    : "—";

  return (
    <section>
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold">Platform metrics</h1>
          <p className="mt-1 text-sm text-slate-600">
            Resource utilization, workload throughput, and platform health.
          </p>
        </div>
        <button
          type="button"
          onClick={() => void loadMetrics(true)}
          disabled={loading || refreshing}
          className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
        >
          {refreshing ? "Refreshing…" : "Refresh"}
        </button>
      </div>

      {error && (
        <div role="alert" className="mt-5 rounded-lg bg-red-50 p-3 text-sm text-red-800">
          Metrics could not be loaded: {error}
        </div>
      )}

      {loading ? (
        <p className="mt-6 text-slate-600">Loading platform metrics…</p>
      ) : (
        <>
          <div className="mt-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <MetricCard
              label="Active providers"
              value={`${metrics.activeProviders} / ${metrics.totalProviders}`}
            />
            <MetricCard
              label="Online clusters"
              value={`${metrics.onlineClusters} / ${metrics.totalClusters}`}
            />
            <MetricCard
              label="GPU utilization"
              value={gpuUtilization}
              detail={`${metrics.allocatedGpus} allocated of ${metrics.totalGpus} GPUs`}
            />
            <MetricCard
              label="Open incidents"
              value={metrics.openIncidents}
            />
            <MetricCard
              label="Queued workloads"
              value={metrics.queuedWorkloads}
            />
            <MetricCard
              label="Running workloads"
              value={metrics.runningWorkloads}
            />
            <MetricCard
              label="Failed workloads (24h)"
              value={metrics.failedWorkloads24h}
            />
            <MetricCard
              label="Request rate"
              value={
                metrics.requestRatePerSecond == null
                  ? "—"
                  : `${metrics.requestRatePerSecond.toFixed(1)}/s`
              }
              detail={
                metrics.p95LatencyMs == null
                  ? undefined
                  : `P95 latency: ${metrics.p95LatencyMs} ms`
              }
            />
          </div>

          {metrics.errorRatePercent != null && (
            <div className="mt-5 rounded-xl bg-white p-5 shadow-sm">
              <p className="text-sm text-slate-500">API error rate</p>
              <p className="mt-2 text-2xl font-semibold">
                {metrics.errorRatePercent.toFixed(2)}%
              </p>
            </div>
          )}

          <p className="mt-5 text-xs text-slate-500">
            Last collected: {metrics.collectedAt
              ? new Date(metrics.collectedAt).toLocaleString()
              : "Not provided by API"}
          </p>
        </>
      )}
    </section>
  );
}