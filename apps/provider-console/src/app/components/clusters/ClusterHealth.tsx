import { StatusBadge } from "../common/StatusBadge";

export interface ClusterHealthSummary {
  clusterId: string;
  clusterName: string;
  region: string;
  status: "HEALTHY" | "DEGRADED" | "UNHEALTHY" | "OFFLINE";
  healthyNodes: number;
  totalNodes: number;
  healthyGpus: number;
  totalGpus: number;
  avgGpuTempC?: number;
  heartbeatLagMs?: number;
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
          Node readiness, GPU health checks, and heartbeat latency across registered provider clusters.
        </p>
      </div>

      {!clusters.length ? (
        <div className="p-8 text-center text-sm text-slate-500">
          No provider clusters registered yet.
        </div>
      ) : (
        <div className="grid gap-4 p-5 md:grid-cols-2 xl:grid-cols-3">
          {clusters.map((cluster) => {
            const nodeRatio =
              cluster.totalNodes > 0
                ? Math.round((cluster.healthyNodes / cluster.totalNodes) * 100)
                : 0;
            const gpuRatio =
              cluster.totalGpus > 0
                ? Math.round((cluster.healthyGpus / cluster.totalGpus) * 100)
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
                  <StatusBadge status={cluster.status} />
                </div>

                <div className="mt-4 space-y-3 text-xs">
                  <div>
                    <div className="mb-1 flex justify-between text-slate-600">
                      <span>Healthy nodes</span>
                      <span className="font-medium tabular-nums text-slate-900">
                        {cluster.healthyNodes}/{cluster.totalNodes} ({nodeRatio}%)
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
                        {cluster.healthyGpus}/{cluster.totalGpus} ({gpuRatio}%)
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