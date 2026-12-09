import { useOperations } from "../hooks/useOperations";
import { MarketChart } from "../components/dashboard/MarketChart";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function MarketPage() {
  const { marketPoints, loading, error, refresh } = useOperations();

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">Marketplace operations</h1>
          <p className="operator-subtitle">
            Monitor clearing prices, bid/offer depth, and utilization across spot pools.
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
        <Loading label="Loading marketplace telemetry…" rows={3} />
      ) : (
        <MarketChart points={marketPoints} />
      )}
    </div>
  );
}