import { useOperations } from "../hooks/useOperations";
import { StatusBadge } from "../components/common/StatusBadge";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function RegionsPage() {
  const { regions, loading, error, refresh } = useOperations();

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">Regions</h1>
          <p className="operator-subtitle">
            Cross-region GPU supply, cluster availability, and spot pricing posture.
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
        <Loading label="Loading regional supply…" rows={3} />
      ) : (
        <div className="grid gap-4 md:grid-cols-3">
          {regions.map((reg) => (
            <article
              key={reg.region}
              className="rounded-xl border border-slate-200 bg-white p-5"
            >
              <div className="flex items-start justify-between gap-2">
                <div>
                  <h2 className="font-semibold text-slate-900">{reg.region}</h2>
                  {reg.label && (
                    <p className="text-xs text-slate-500">{reg.label}</p>
                  )}
                </div>
                <StatusBadge status={reg.status} />
              </div>
              <dl className="mt-4 grid grid-cols-2 gap-3 border-t border-slate-100 pt-3 text-xs">
                <div>
                  <dt className="text-slate-500">Clusters</dt>
                  <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
                    {reg.healthyClusters} / {reg.totalClusters}
                  </dd>
                </div>
                <div>
                  <dt className="text-slate-500">Available GPUs</dt>
                  <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
                    {reg.availableGpus} / {reg.totalGpus}
                  </dd>
                </div>
              </dl>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}