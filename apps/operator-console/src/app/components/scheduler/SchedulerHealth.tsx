import { useEffect, useState } from "react";
import { StatusBadge } from "../common/StatusBadge";
import type {
  SchedulerHealthStatus,
  SchedulerStrategy,
} from "../../types/scheduler";

export function SchedulerHealth({
  health,
  onUpdateStrategy,
  onTriggerCycle,
}: {
  health: SchedulerHealthStatus | null;
  onUpdateStrategy: (
    strategy: SchedulerStrategy,
    preemptionEnabled: boolean,
  ) => Promise<unknown> | void;
  onTriggerCycle: () => Promise<unknown> | void;
}) {
  const [strategy, setStrategy] = useState<SchedulerStrategy>(
    health?.strategy ?? "STRICT_PACK",
  );
  const [preemptionEnabled, setPreemptionEnabled] = useState<boolean>(
    health?.preemptionEnabled ?? true,
  );
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (health?.strategy) {
      setStrategy(health.strategy);
    }
    if (typeof health?.preemptionEnabled === "boolean") {
      setPreemptionEnabled(health.preemptionEnabled);
    }
  }, [health?.strategy, health?.preemptionEnabled]);

  const handleApply = async () => {
    setBusy(true);
    try {
      await onUpdateStrategy(strategy, preemptionEnabled);
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 pb-4">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Scheduler control & health
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Tune GPU placement policy, preemption behavior, and trigger immediate scheduling sweeps.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <StatusBadge status={health?.status ?? "UNKNOWN"} />
          <button
            type="button"
            disabled={busy}
            onClick={async () => {
              setBusy(true);
              try {
                await onTriggerCycle();
              } finally {
                setBusy(false);
              }
            }}
            className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-60"
          >
            Run cycle now
          </button>
        </div>
      </div>

      <div className="mt-4 flex flex-wrap items-end gap-4">
        <div>
          <label
            htmlFor="scheduler-strategy-select"
            className="mb-1 block text-xs font-medium text-slate-700"
          >
            Placement strategy
          </label>
          <select
            id="scheduler-strategy-select"
            value={strategy}
            onChange={(e) => setStrategy(e.target.value as SchedulerStrategy)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="STRICT_PACK">STRICT_PACK</option>
            <option value="SPREAD">SPREAD</option>
            <option value="BIN_PACK_PREEMPT">BIN_PACK_PREEMPT</option>
          </select>
        </div>

        <label className="flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-xs text-slate-700">
          <input
            type="checkbox"
            checked={preemptionEnabled}
            onChange={(e) => setPreemptionEnabled(e.target.checked)}
            className="h-4 w-4 rounded border-slate-300"
          />
          <span>Enable spot preemption</span>
        </label>

        <button
          type="button"
          disabled={busy}
          onClick={() => void handleApply()}
          className="rounded-lg bg-slate-900 px-4 py-2 text-xs font-medium text-white hover:bg-slate-800 disabled:opacity-60"
        >
          {busy ? "Applying…" : "Apply policy"}
        </button>
      </div>
    </section>
  );
}