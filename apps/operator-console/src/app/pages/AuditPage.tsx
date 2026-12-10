import { useMemo, useState } from "react";
import { useScheduler } from "../hooks/useScheduler";
import { PlacementTable } from "../components/scheduler/PlacementTable";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function AuditPage() {
  const { placements, loading, error, refresh } = useScheduler(0);
  const [outcomeFilter, setOutcomeFilter] = useState<string>("ALL");
  const [search, setSearch] = useState("");

  const filteredPlacements = useMemo(() => {
    return placements.filter((rec) => {
      const matchesOutcome =
        outcomeFilter === "ALL" || rec.outcome === outcomeFilter;
      const q = search.trim().toLowerCase();
      const matchesQuery =
        !q ||
        rec.id.toLowerCase().includes(q) ||
        rec.workloadId.toLowerCase().includes(q) ||
        rec.nodeId.toLowerCase().includes(q) ||
        rec.clusterId.toLowerCase().includes(q) ||
        rec.gpuModel.toLowerCase().includes(q);
      return matchesOutcome && matchesQuery;
    });
  }, [placements, outcomeFilter, search]);

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">Scheduling & placement audit</h1>
          <p className="operator-subtitle">
            Inspect historical GPU placement outcomes, preemptions, and decision latency.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <input
            type="search"
            aria-label="Search placement audit"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Filter workload, node, cluster…"
            className="w-56 rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          />
          <select
            aria-label="Filter placements by outcome"
            value={outcomeFilter}
            onChange={(e) => setOutcomeFilter(e.target.value)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All outcomes</option>
            <option value="PLACED">PLACED</option>
            <option value="PREEMPTED">PREEMPTED</option>
            <option value="REJECTED">REJECTED</option>
            <option value="PENDING">PENDING</option>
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
        <Loading label="Loading placement audit log…" rows={4} />
      ) : (
        <PlacementTable placements={filteredPlacements} />
      )}
    </div>
  );
}