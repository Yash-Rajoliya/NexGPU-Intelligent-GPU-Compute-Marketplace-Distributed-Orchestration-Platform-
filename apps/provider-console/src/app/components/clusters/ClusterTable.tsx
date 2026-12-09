import { StatusBadge } from "../common/StatusBadge";
import type { ProviderCluster } from "../../services/clusters";

export function ClusterTable({
  clusters,
  selectedClusterId,
  onSelectCluster,
  onSyncHeartbeat,
}: {
  clusters: ProviderCluster[];
  selectedClusterId?: string | null;
  onSelectCluster?: (cluster: ProviderCluster) => void;
  onSyncHeartbeat?: (clusterId: string) => void;
}) {
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
      <table className="w-full min-w-[780px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            {[
              "Cluster",
              "Region / Zone",
              "Nodes",
              "GPUs (Avail / Healthy)",
              "Health",
              "Actions",
            ].map((header) => (
              <th key={header} className="px-4 py-3 font-medium">
                {header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-200">
          {clusters.map((cluster) => {
            const safeTotalGpus = Math.max(0, cluster.totalGpus);
            const safeAvailableGpus = Math.max(
              0,
              Math.min(safeTotalGpus, cluster.availableGpus),
            );
            const safeHealthyGpus = Math.max(
              0,
              Math.min(safeTotalGpus, cluster.healthyGpus),
            );
            const isSelected = selectedClusterId === cluster.id;

            return (
              <tr
                key={cluster.id}
                onClick={
                  onSelectCluster ? () => onSelectCluster(cluster) : undefined
                }
                className={`transition ${
                  isSelected ? "bg-blue-50/40" : ""
                } ${onSelectCluster ? "cursor-pointer hover:bg-slate-50" : ""}`}
              >
                <td className="px-4 py-3">
                  <p className="font-medium text-slate-900">{cluster.name}</p>
                  <p className="mt-0.5 font-mono text-xs text-slate-500">
                    {cluster.id}
                  </p>
                </td>
                <td className="px-4 py-3 text-slate-700">
                  <p>{cluster.region}</p>
                  {cluster.zone && (
                    <p className="text-xs text-slate-500">{cluster.zone}</p>
                  )}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  {cluster.healthyNodes} / {cluster.totalNodes}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  <p className="font-medium text-slate-900">
                    {safeAvailableGpus} / {safeTotalGpus} free
                  </p>
                  <p className="text-xs text-slate-500">
                    {safeHealthyGpus} / {safeTotalGpus} healthy
                  </p>
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={cluster.status} />
                </td>
                <td
                  className="px-4 py-3"
                  onClick={(e) => e.stopPropagation()}
                >
                  <div className="flex items-center gap-2">
                    {onSelectCluster && (
                      <button
                        type="button"
                        onClick={() => onSelectCluster(cluster)}
                        className="rounded-lg border border-slate-200 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                      >
                        Nodes
                      </button>
                    )}
                    {onSyncHeartbeat && (
                      <button
                        type="button"
                        onClick={() => onSyncHeartbeat(cluster.id)}
                        className="rounded-lg border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                      >
                        Sync
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            );
          })}
          {!clusters.length && (
            <tr>
              <td
                colSpan={6}
                className="px-4 py-8 text-center text-slate-500"
              >
                No clusters registered for this provider.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}