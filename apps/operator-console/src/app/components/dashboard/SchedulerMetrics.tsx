import { StatusBadge } from "../common/StatusBadge";
import type { SchedulerHealthStatus } from "../../types/scheduler";

export function SchedulerMetrics({
  health,
}: {
  health: SchedulerHealthStatus | null;
}) {
  if (!health) {
    return (
      <section className="rounded-xl border border-slate-200 bg-white p-5 text-sm text-slate-500">
        Scheduler telemetry unavailable.
      </section>
    );
  }

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-4">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            GPU scheduler telemetry
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Strategy{" "}
            <span className="font-mono font-medium text-slate-800">
              {health.strategy}
            </span>{" "}
            • Poll {health.pollIntervalMs}ms • Preemption{" "}
            {health.preemptionEnabled ? "enabled" : "disabled"}
            {health.checkpointBeforePreempt
              ? " • Checkpoint-guarded"
              : ""}
          </p>
        </div>
        <StatusBadge status={health.status} />
      </div>

      <dl className="mt-4 grid grid-cols-2 gap-4 sm:grid-cols-4">
        <div>
          <dt className="text-xs text-slate-500">Queue depth</dt>
          <dd className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {Math.max(0, health.queueDepth)}
          </dd>
        </div>
        <div>
          <dt className="text-xs text-slate-500">Placements / min</dt>
          <dd className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {Math.max(0, health.placementsPerMinute)}
          </dd>
        </div>
        <div>
          <dt className="text-xs text-slate-500">p50 / p99 latency</dt>
          <dd className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {Math.max(0, health.schedulingLatencyP50Ms)} /{" "}
            {Math.max(0, health.schedulingLatencyP99Ms)} ms
          </dd>
        </div>
        <div>
          <dt className="text-xs text-slate-500">Pending preemptions</dt>
          <dd className="mt-1 text-xl font-semibold tabular-nums text-slate-900">
            {Math.max(0, health.pendingPreemptions)}
          </dd>
        </div>
      </dl>
    </section>
  );
}