import { useMemo, useState } from "react";
import { useCapacity } from "../hooks/useCapacity";
import { CapacityChart } from "../components/dashboard/CapacityChart";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function CapacityPage() {
  const [regionFilter, setRegionFilter] = useState<string>("ALL");
  const { series, pools, loading, error, refresh, rebalance } =
    useCapacity(regionFilter);
  const [rebalancingRegion, setRebalancingRegion] = useState<string | null>(
    null,
  );
  const [statusBanner, setStatusBanner] = useState<string | null>(null);

  const regions = useMemo(() => {
    const names = new Set<string>();
    for (const p of pools) names.add(p.region);
    for (const s of series) names.add(s.region);
    return Array.from(names).sort();
  }, [pools, series]);

  const totals = useMemo(() => {
    const totalGpus = pools.reduce(
      (sum, p) => sum + (Number.isFinite(p.totalGpus) ? Math.max(0, p.totalGpus) : 0),
      0,
    );
    const allocatedGpus = pools.reduce(
      (sum, p) =>
        sum + (Number.isFinite(p.allocatedGpus) ? Math.max(0, p.allocatedGpus) : 0),
      0,
    );
    const availableGpus = pools.reduce(
      (sum, p) =>
        sum + (Number.isFinite(p.availableGpus) ? Math.max(0, p.availableGpus) : 0),
      0,
    );
    const utilizationPct =
      totalGpus > 0 ? Math.round((allocatedGpus / totalGpus) * 100) : 0;
    return { totalGpus, allocatedGpus, availableGpus, utilizationPct };
  }, [pools]);

  const handleRebalance = async (region: string) => {
    setRebalancingRegion(region);
    setStatusBanner(null);
    try {
      const res = await rebalance(region);
      setStatusBanner(
        `Rebalanced ${res.region} (${res.status}): adjusted ${res.adjustedWorkloads} workloads.`,
      );
    } finally {
      setRebalancingRegion(null);
    }
  };

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">Capacity management</h1>
          <p className="operator-subtitle">
            Inspect GPU pools by region and trigger capacity rebalancing when needed.
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <select
            aria-label="Filter capacity by region"
            value={regionFilter}
            onChange={(e) => setRegionFilter(e.target.value)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All regions</option>
            {regions.map((reg) => (
              <option key={reg} value={reg}>
                {reg}
              </option>
            ))}
          </select>
          <button
            type="button"
            onClick={() => void refresh()}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh
          </button>
        </div>
      </div>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}

      {statusBanner && (
        <div
          role="status"
          className="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
        >
          {statusBanner}
        </div>
      )}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Total pool GPUs</p>
          <p className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {totals.totalGpus}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Allocated GPUs</p>
          <p className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {totals.allocatedGpus}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Free GPUs</p>
          <p className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {totals.availableGpus}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Pool utilization</p>
          <p className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {totals.utilizationPct}%
          </p>
        </div>
      </div>

      {loading ? (
        <Loading label="Loading capacity pools…" rows={4} />
      ) : (
        <>
          <CapacityChart points={series} />

          <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
            <table className="w-full min-w-[700px] text-left text-sm">
              <thead className="bg-slate-50 text-slate-600">
                <tr>
                  {[
                    "Region",
                    "GPU Model",
                    "Allocation",
                    "Utilization",
                    "Avg Spot",
                    "Action",
                  ].map((h) => (
                    <th key={h} className="px-4 py-3 font-medium">
                      {h}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {pools.map((pool) => {
                  const total = Math.max(0, pool.totalGpus);
                  const allocated = Math.max(
                    0,
                    Math.min(total, pool.allocatedGpus),
                  );
                  const util =
                    typeof pool.utilizationPct === "number" &&
                    Number.isFinite(pool.utilizationPct)
                      ? pool.utilizationPct
                      : total > 0
                        ? Math.round((allocated / total) * 100)
                        : 0;
                  return (
                    <tr key={`${pool.region}-${pool.gpuModel}`}>
                      <td className="px-4 py-3 font-medium text-slate-900">
                        {pool.region}
                      </td>
                      <td className="px-4 py-3 text-slate-700">
                        {pool.gpuModel}
                      </td>
                      <td className="px-4 py-3 tabular-nums text-slate-700">
                        {allocated} / {total}
                      </td>
                      <td className="px-4 py-3 tabular-nums text-slate-700">
                        {util}%
                      </td>
                      <td className="px-4 py-3 tabular-nums text-slate-700">
                        ${pool.avgSpotPriceUsd.toFixed(2)}/hr
                      </td>
                      <td className="px-4 py-3">
                        <button
                          type="button"
                          disabled={rebalancingRegion === pool.region}
                          onClick={() => void handleRebalance(pool.region)}
                          className="rounded-lg border border-slate-300 px-3 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100 disabled:opacity-60"
                        >
                          {rebalancingRegion === pool.region
                            ? "Rebalancing…"
                            : "Rebalance"}
                        </button>
                      </td>
                    </tr>
                  );
                })}
                {!pools.length && (
                  <tr>
                    <td
                      colSpan={6}
                      className="px-4 py-8 text-center text-slate-500"
                    >
                      No GPU capacity pools available for this region.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}