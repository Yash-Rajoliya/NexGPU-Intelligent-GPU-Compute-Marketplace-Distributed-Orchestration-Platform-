import { useState } from "react";
import { useCapacity } from "../hooks/useCapacity";
import { CapacityChart } from "../components/dashboard/CapacityChart";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function CapacityPage() {
  const { series, pools, loading, error, refresh, rebalance } = useCapacity();
  const [rebalancingRegion, setRebalancingRegion] = useState<string | null>(null);

  const handleRebalance = async (region: string) => {
    setRebalancingRegion(region);
    try {
      await rebalance(region);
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
        <button
          type="button"
          onClick={() => void refresh()}
          className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
        >
          Refresh
        </button>
      </div>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}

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
                {pools.map((pool) => (
                  <tr key={`${pool.region}-${pool.gpuModel}`}>
                    <td className="px-4 py-3 font-medium text-slate-900">
                      {pool.region}
                    </td>
                    <td className="px-4 py-3 text-slate-700">{pool.gpuModel}</td>
                    <td className="px-4 py-3 tabular-nums text-slate-700">
                      {pool.allocatedGpus} / {pool.totalGpus}
                    </td>
                    <td className="px-4 py-3 tabular-nums text-slate-700">
                      {pool.utilizationPct}%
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
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}