import { StatusBadge } from "../common/StatusBadge";
import type { ClusterSummary } from "../../types/operations";

export function ClusterHealth({
  clusters,
  onSelectCluster,
}: {
  clusters: ClusterSummary[];
  onSelectCluster?: (cluster: ClusterSummary) => void;
}) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="border-b border-slate-200 p-5">
        <h2 className="text-base font-semibold text-slate-900">
          Cluster health matrix
        </h2>
        <p className="mt-1 text-sm text-slate-500">
          Real-time node readiness, free GPU capacity, and control-plane heartbeat lag.
        </p>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full min-w-[760px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {[
                "Cluster",
                "Provider",
                "Region",
                "Healthy Nodes",
                "Available GPUs",
                "Heartbeat Lag",
                "Status",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {clusters.map((cluster) => (
              <tr
                key={cluster.id}
                onClick={
                  onSelectCluster ? () => onSelectCluster(cluster) : undefined
                }
                className={
                  onSelectCluster ? "cursor-pointer transition hover:bg-slate-50" : ""
                }
              >
                <td className="px-4 py-3">
                  <p className="font-medium text-slate-900">{cluster.name}</p>
                  <p className="font-mono text-xs text-slate-500">{cluster.id}</p>
                </td>
                <td className="px-4 py-3 font-mono text-xs text-slate-700">
                  {cluster.providerId}
                </td>
                <td className="px-4 py-3 text-slate-700">{cluster.region}</td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  {cluster.healthyNodes} / {cluster.totalNodes}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-900">
                  {cluster.availableGpus} / {cluster.totalGpus}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-600">
                  {typeof cluster.heartbeatLagMs === "number"
                    ? `${cluster.heartbeatLagMs} ms`
                    : "—"}
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={cluster.status} />
                </td>
              </tr>
            ))}
            {!clusters.length && (
              <tr>
                <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                  No clusters reported for the selected filter.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}