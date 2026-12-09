import { useEffect, useState } from "react";
import { useOperations } from "../hooks/useOperations";
import { StatusBadge } from "../components/common/StatusBadge";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function NodesPage() {
  const { clusters, nodes, loading, error, refresh, loadClusterNodes } =
    useOperations();
  const [selectedClusterId, setSelectedClusterId] = useState<string>("");

  useEffect(() => {
    const target = selectedClusterId || clusters[0]?.id;
    if (target) {
      void loadClusterNodes(target);
    }
  }, [selectedClusterId, clusters, loadClusterNodes]);

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">Cluster nodes</h1>
          <p className="operator-subtitle">
            Monitor host utilization, GPU allocations, and heartbeat recency per cluster.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <select
            aria-label="Select cluster"
            value={selectedClusterId || clusters[0]?.id || ""}
            onChange={(e) => setSelectedClusterId(e.target.value)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            {clusters.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name} ({c.id})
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

      {loading ? (
        <Loading label="Loading nodes…" rows={4} />
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
          <table className="w-full min-w-[720px] text-left text-sm">
            <thead className="bg-slate-50 text-slate-600">
              <tr>
                {["Node", "Hostname", "GPU Model", "Allocation", "Status"].map(
                  (h) => (
                    <th key={h} className="px-4 py-3 font-medium">
                      {h}
                    </th>
                  ),
                )}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {nodes.map((node) => (
                <tr key={node.id}>
                  <td className="px-4 py-3 font-mono text-xs text-slate-900">
                    {node.id}
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-700">
                    {node.hostname}
                  </td>
                  <td className="px-4 py-3 text-slate-800">{node.gpuModel}</td>
                  <td className="px-4 py-3 tabular-nums text-slate-700">
                    {node.allocatedGpus} / {node.totalGpus}
                  </td>
                  <td className="px-4 py-3">
                    <StatusBadge status={node.status} />
                  </td>
                </tr>
              ))}
              {!nodes.length && (
                <tr>
                  <td colSpan={5} className="px-4 py-8 text-center text-slate-500">
                    No nodes listed for this cluster.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}