import { useScheduler } from "../hooks/useScheduler";
import { SchedulerHealth } from "../components/scheduler/SchedulerHealth";
import { QueueDepth } from "../components/scheduler/QueueDepth";
import { PlacementTable } from "../components/scheduler/PlacementTable";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function SchedulerPage() {
  const {
    health,
    queueBuckets,
    placements,
    loading,
    error,
    refresh,
    setStrategy,
    triggerCycle,
  } = useScheduler(10000);

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">GPU scheduler</h1>
          <p className="operator-subtitle">
            Control placement strategies, preemption settings, queue depth, and placement audit logs.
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

      {loading && !health ? (
        <Loading label="Loading scheduler state…" rows={4} />
      ) : (
        <>
          <SchedulerHealth
            health={health}
            onUpdateStrategy={setStrategy}
            onTriggerCycle={triggerCycle}
          />
          <QueueDepth buckets={queueBuckets} />
          <PlacementTable placements={placements} />
        </>
      )}
    </div>
  );
}