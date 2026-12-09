import { StatusBadge } from "../common/StatusBadge";
import type { ClusterStatus } from "../../services/clusters";

export interface ClusterHealthSummary {
  clusterId: string;
  clusterName: string;
  region: string;
  status: ClusterStatus;
  healthyNodes: number;
  totalNodes: number;
  healthyGpus: number;
  totalGpus: number;
  avgGpuTempC?: number;
  heartbeatLagMs?: number;
}

export function deriveEffectiveClusterHealth(
  cluster: ClusterHealthSummary,
): ClusterStatus {
  const normalized = cluster.status.toUpperCase() as ClusterStatus;
  if (normalized === "OFFLINE" || normalized === "UNHEALTHY") {
    return normalized;
  }
  if (cluster.totalNodes > 0 && cluster.healthyNodes === 0) {
    return "UNHEALTHY";
  }
  if (cluster.totalGpus > 0 && cluster.healthyGpus === 0) {
    return "UNHEALTHY";
  }
  if (
    cluster.healthyNodes < cluster.totalNodes ||
    cluster.healthyGpus < cluster.totalGpus ||
    (typeof cluster.heartbeatLagMs === "number" && cluster.heartbeatLagMs > 250) ||
    (typeof cluster.avgGpuTempC === "number" && cluster.avgGpuTempC >= 82)
  ) {
    return "DEGRADED";
  }
  return "HEALTHY";
}

export function ClusterHealth({
  clusters,
  onSelectCluster,
}: {
  clusters: ClusterHealthSummary[];
  onSelectCluster?: (cluster: ClusterHealthSummary) => void;
}) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="border-b border-slate-200 p-5">
        <h2 className="text-base font-semibold text-slate-900">
          Cluster health & telemetry
        </h2>
        <p className="mt-1 text-sm text-slate-500">
          Computed node readiness, GPU health checks, thermal load, and heartbeat lag.
        </p>
      </div>

      {!clusters.length ? (
        <div className="p-8 text-center text-sm text-slate-500">
          No provider clusters registered yet.
        </div>
      ) : (
        <div className="grid gap-4 p-5 md:grid-cols-2 xl:grid-cols-3">
          {clusters.map((cluster) => {
            const safeTotalNodes = Math.max(0, cluster.totalNodes);
            const safeHealthyNodes = Math.max(
              0,
              Math.min(safeTotalNodes, cluster.healthyNodes),
            );
            const safeTotalGpus = Math.max(0, cluster.totalGpus);
            const safeHealthyGpus = Math.max(
              0,
              Math.min(safeTotalGpus, cluster.healthyGpus),
            );
            const effectiveStatus = deriveEffectiveClusterHealth({
              ...cluster,
              totalNodes: safeTotalNodes,
              healthyNodes: safeHealthyNodes,
              totalGpus: safeTotalGpus,
              healthyGpus: safeHealthyGpus,
            });

            const nodeRatio =
              safeTotalNodes > 0
                ? Math.round((safeHealthyNodes / safeTotalNodes) * 100)
                : 0;
            const gpuRatio =
              safeTotalGpus > 0
                ? Math.round((safeHealthyGpus / safeTotalGpus) * 100)
                : 0;

            return (
              <article
                key={cluster.clusterId}
                onClick={
                  onSelectCluster ? () => onSelectCluster(cluster) : undefined
                }
                className={`rounded-xl border border-slate-200 bg-slate-50/40 p-4 transition ${
                  onSelectCluster
                    ? "cursor-pointer hover:border-slate-300 hover:bg-white"
                    : ""
                }`}
              >
                <div className="flex items-start justify-between gap-3">
                  <div className="min-w-0">
                    <h3 className="truncate font-semibold text-slate-900">
                      {cluster.clusterName}
                    </h3>
                    <p className="mt-0.5 truncate font-mono text-xs text-slate-500">
                      {cluster.clusterId} • {cluster.region}
                    </p>
                  </div>
                  <StatusBadge status={effectiveStatus} />
                </div>

                <div className="mt-4 space-y-3 text-xs">
                  <div>
                    <div className="mb-1 flex justify-between text-slate-600">
                      <span>Healthy nodes</span>
                      <span className="font-medium tabular-nums text-slate-900">
                        {safeHealthyNodes}/{safeTotalNodes} ({nodeRatio}%)
                      </span>
                    </div>
                    <div className="h-1.5 w-full overflow-hidden rounded-full bg-slate-200">
                      <div
                        className="h-full rounded-full bg-emerald-600"
                        style={{ width: `${nodeRatio}%` }}
                      />
                    </div>
                  </div>

                  <div>
                    <div className="mb-1 flex justify-between text-slate-600">
                      <span>Healthy GPUs</span>
                      <span className="font-medium tabular-nums text-slate-900">
                        {safeHealthyGpus}/{safeTotalGpus} ({gpuRatio}%)
                      </span>
                    </div>
                    <div className="h-1.5 w-full overflow-hidden rounded-full bg-slate-200">
                      <div
                        className="h-full rounded-full bg-blue-600"
                        style={{ width: `${gpuRatio}%` }}
                      />
                    </div>
                  </div>
                </div>

                <dl className="mt-4 grid grid-cols-2 gap-2 border-t border-slate-200/80 pt-3 text-xs">
                  <div>
                    <dt className="text-slate-500">Avg GPU temp</dt>
                    <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
                      {typeof cluster.avgGpuTempC === "number"
                        ? `${cluster.avgGpuTempC.toFixed(1)} °C`
                        : "—"}
                    </dd>
                  </div>
                  <div>
                    <dt className="text-slate-500">Heartbeat lag</dt>
                    <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
                      {typeof cluster.heartbeatLagMs === "number"
                        ? `${cluster.heartbeatLagMs} ms`
                        : "—"}
                    </dd>
                  </div>
                </dl>
              </article>
            );
          })}
        </div>
      )}
    </section>
  );
}