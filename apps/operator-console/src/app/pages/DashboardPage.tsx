import { useEffect, useMemo, useState } from "react";
import { useOperations } from "../hooks/useOperations";
import { useCapacity } from "../hooks/useCapacity";
import { useScheduler } from "../hooks/useScheduler";
import { operatorStore } from "../store/operatorStore";
import { ClusterHealth } from "../components/dashboard/ClusterHealth";
import { CapacityChart } from "../components/dashboard/CapacityChart";
import { MarketChart } from "../components/dashboard/MarketChart";
import { SchedulerMetrics } from "../components/dashboard/SchedulerMetrics";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function DashboardPage() {
  const [pollIntervalMs, setPollIntervalMs] = useState<number>(
    () => operatorStore.getState().pollIntervalMs,
  );
  const [selectedRegion, setSelectedRegion] = useState<string>(
    () => operatorStore.getState().selectedRegion,
  );

  useEffect(() => {
    const sync = () => {
      const s = operatorStore.getState();
      setPollIntervalMs(s.pollIntervalMs);
      setSelectedRegion(s.selectedRegion);
    };
    sync();
    return operatorStore.subscribe(sync);
  }, []);

  const {
    regions,
    clusters,
    gpus,
    services,
    marketPoints,
    loading,
    error,
    refresh: refreshOps,
  } = useOperations(selectedRegion, pollIntervalMs);
  const { series, refresh: refreshCapacity } = useCapacity(selectedRegion);
  const { health, refresh: refreshScheduler } = useScheduler(pollIntervalMs);

  const handleRefreshAll = () => {
    void refreshOps();
    void refreshCapacity();
    void refreshScheduler();
  };

  const totals = useMemo(() => {
    const totalGpus = gpus.length;
    const allocatedGpus = gpus.filter((g) => g.allocated).length;
    const healthyServices = services.filter(
      (s) => s.status === "HEALTHY",
    ).length;
    const healthyClusters = clusters.filter(
      (c) => c.status === "HEALTHY",
    ).length;
    return {
      totalGpus,
      allocatedGpus,
      healthyClusters,
      totalClusters: clusters.length,
      healthyServices,
      totalServices: services.length,
    };
  }, [gpus, clusters, services]);

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">Operations overview</h1>
          <p className="operator-subtitle">
            Global DGCM control-plane health, GPU allocation, spot market depth, and scheduler metrics.
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <select
            aria-label="Filter dashboard by region"
            value={selectedRegion}
            onChange={(e) => operatorStore.setSelectedRegion(e.target.value)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All regions</option>
            {regions.map((r) => (
              <option key={r.region} value={r.region}>
                {r.region}
              </option>
            ))}
          </select>
          <button
            type="button"
            onClick={handleRefreshAll}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh telemetry
          </button>
        </div>
      </div>

      {error && <ErrorState message={error} onRetry={handleRefreshAll} />}

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs text-slate-500">Tracked GPUs</p>
          <p className="mt-1 text-2xl font-semibold tabular-nums text-slate-900">
            {totals.totalGpus}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs text-slate-500">Allocated GPUs</p>
          <p className="mt-1 text-2xl font-semibold tabular-nums text-slate-900">
            {totals.allocatedGpus}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs text-slate-500">Healthy clusters</p>
          <p className="mt-1 text-2xl font-semibold tabular-nums text-slate-900">
            {totals.healthyClusters} / {totals.totalClusters}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs text-slate-500">Healthy microservices</p>
          <p className="mt-1 text-2xl font-semibold tabular-nums text-slate-900">
            {totals.healthyServices} / {totals.totalServices}
          </p>
        </div>
      </div>

      {loading && !clusters.length ? (
        <Loading label="Loading operations dashboard…" rows={4} />
      ) : (
        <>
          <SchedulerMetrics health={health} />
          <div className="grid gap-6 lg:grid-cols-2">
            <CapacityChart points={series} />
            <MarketChart points={marketPoints} />
          </div>
          <ClusterHealth clusters={clusters} />
        </>
      )}
    </div>
  );
}