import { StatusBadge } from "../common/StatusBadge";
import type { PlacementRecord } from "../../types/scheduler";

export function PlacementTable({
  placements,
}: {
  placements: PlacementRecord[];
}) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-200 p-5">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Recent scheduling placements
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Audit of scheduler allocation decisions, preemption events, and placement latency.
          </p>
        </div>
        <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium tabular-nums text-slate-700">
          {placements.length} records
        </span>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full min-w-[780px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {[
                "Placement",
                "Workload",
                "Target Node / Cluster",
                "Accelerator",
                "Decision Time",
                "Outcome",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {placements.map((rec) => (
              <tr key={rec.id}>
                <td className="px-4 py-3 font-mono text-xs text-slate-900">
                  {rec.id}
                </td>
                <td className="px-4 py-3">
                  <p className="font-mono text-xs font-medium text-slate-900">
                    {rec.workloadId}
                  </p>
                  {rec.workloadName && (
                    <p className="text-xs text-slate-500">{rec.workloadName}</p>
                  )}
                  {rec.reason && (
                    <p className="text-xs text-amber-700">{rec.reason}</p>
                  )}
                </td>
                <td className="px-4 py-3 text-xs text-slate-700">
                  <p className="font-mono">{rec.nodeId}</p>
                  <p className="text-slate-500">
                    {rec.clusterId} ({rec.region})
                  </p>
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  {rec.gpuCount}× {rec.gpuModel}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-600">
                  {rec.decisionTimeMs} ms
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={rec.outcome} />
                </td>
              </tr>
            ))}
            {!placements.length && (
              <tr>
                <td colSpan={6} className="px-4 py-8 text-center text-slate-500">
                  No placement records available.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}