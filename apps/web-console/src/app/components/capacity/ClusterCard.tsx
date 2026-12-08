import type { ClusterRow } from "./ClusterTable";

export function ClusterCard({
  cluster,
  onSelect,
}: {
  cluster: ClusterRow;
  onSelect?: (cluster: ClusterRow) => void;
}) {
  const safeTotal = Math.max(0, cluster.totalGpus);
  const safeAvailable = Math.max(0, Math.min(safeTotal, cluster.availableGpus));
  const allocatedGpus = Math.max(0, safeTotal - safeAvailable);
  const utilizationPct =
    safeTotal > 0 ? Math.round((allocatedGpus / safeTotal) * 100) : 0;

  const isHealthy =
    cluster.status.toUpperCase() === "HEALTHY" ||
    cluster.status.toUpperCase() === "ACTIVE" ||
    cluster.status.toUpperCase() === "ONLINE";

  return (
    <article
      onClick={onSelect ? () => onSelect(cluster) : undefined}
      className={`rounded-xl border border-slate-200 bg-white p-5 transition ${
        onSelect ? "cursor-pointer hover:border-slate-300 hover:shadow-xs" : ""
      }`}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <h3 className="truncate font-semibold text-slate-900">{cluster.name}</h3>
          <p className="mt-0.5 truncate font-mono text-xs text-slate-500">
            {cluster.id}
          </p>
        </div>
        <span
          className={`shrink-0 rounded-full px-2.5 py-0.5 text-xs font-medium ${
            isHealthy
              ? "bg-emerald-50 text-emerald-700"
              : "bg-amber-50 text-amber-700"
          }`}
        >
          {cluster.status}
        </span>
      </div>

      <dl className="mt-4 grid grid-cols-2 gap-3 border-t border-slate-100 pt-4 text-sm">
        <div>
          <dt className="text-xs text-slate-500">Region</dt>
          <dd className="mt-0.5 font-medium text-slate-800">{cluster.region}</dd>
        </div>
        <div>
          <dt className="text-xs text-slate-500">Provider</dt>
          <dd className="mt-0.5 truncate font-mono text-xs text-slate-700">
            {cluster.providerId}
          </dd>
        </div>
        <div>
          <dt className="text-xs text-slate-500">Available GPUs</dt>
          <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
            {safeAvailable.toLocaleString()} / {safeTotal.toLocaleString()}
          </dd>
        </div>
        <div>
          <dt className="text-xs text-slate-500">Utilization</dt>
          <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
            {utilizationPct}%
          </dd>
        </div>
      </dl>

      <div className="mt-4">
        <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
          <div
            className="h-full rounded-full bg-slate-900 transition-all"
            style={{ width: `${utilizationPct}%` }}
          />
        </div>
      </div>
    </article>
  );
}