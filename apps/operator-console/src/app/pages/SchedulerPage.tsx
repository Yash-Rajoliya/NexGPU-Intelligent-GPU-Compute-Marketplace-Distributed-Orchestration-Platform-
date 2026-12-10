import { useEffect, useState } from "react";
import { useScheduler } from "../hooks/useScheduler";
import { operatorStore } from "../store/operatorStore";
import { SchedulerHealth } from "../components/scheduler/SchedulerHealth";
import { QueueDepth } from "../components/scheduler/QueueDepth";
import { PlacementTable } from "../components/scheduler/PlacementTable";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function SchedulerPage() {
  const [pollIntervalMs, setPollIntervalMs] = useState<number>(
    () => operatorStore.getState().pollIntervalMs,
  );
  const [feedback, setFeedback] = useState<string | null>(null);

  useEffect(() => {
    const sync = () => setPollIntervalMs(operatorStore.getState().pollIntervalMs);
    sync();
    return operatorStore.subscribe(sync);
  }, []);

  const {
    health,
    queueBuckets,
    placements,
    loading,
    error,
    refresh,
    setStrategy,
    triggerCycle,
  } = useScheduler(pollIntervalMs);

  const handleUpdateStrategy = async (
    strategy: Parameters<typeof setStrategy>[0],
    preemptionEnabled: boolean,
  ) => {
    setFeedback(null);
    const updated = await setStrategy(strategy, preemptionEnabled);
    setFeedback(
      `Scheduler strategy set to ${updated.strategy} (preemption ${
        updated.preemptionEnabled ? "enabled" : "disabled"
      }).`,
    );
  };

  const handleTriggerCycle = async () => {
    setFeedback(null);
    const res = await triggerCycle();
    setFeedback(
      `Triggered scheduling cycle at ${res.triggeredAt} (${res.evaluatedJobs} jobs evaluated).`,
    );
  };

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

      {feedback && (
        <div
          role="status"
          className="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
        >
          {feedback}
        </div>
      )}

      {loading && !health ? (
        <Loading label="Loading scheduler state…" rows={4} />
      ) : (
        <>
          <SchedulerHealth
            health={health}
            onUpdateStrategy={handleUpdateStrategy}
            onTriggerCycle={handleTriggerCycle}
          />
          <QueueDepth buckets={queueBuckets} />
          <PlacementTable placements={placements} />
        </>
      )}
    </div>
  );
}