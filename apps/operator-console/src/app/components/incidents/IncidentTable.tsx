import { StatusBadge } from "../common/StatusBadge";
import type { OperatorIncident } from "../../types/incidents";

export function IncidentTable({
  incidents,
  selectedIncidentId,
  onSelectIncident,
  onResolveIncident,
}: {
  incidents: OperatorIncident[];
  selectedIncidentId?: string | null;
  onSelectIncident?: (incident: OperatorIncident) => void;
  onResolveIncident?: (incident: OperatorIncident) => void;
}) {
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
      <table className="w-full min-w-[780px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            {[
              "Incident",
              "Severity",
              "Target",
              "Impact",
              "Assignee",
              "Status",
              "Actions",
            ].map((header) => (
              <th key={header} className="px-4 py-3 font-medium">
                {header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-200">
          {incidents.map((inc) => {
            const isSelected = selectedIncidentId === inc.id;
            return (
              <tr
                key={inc.id}
                onClick={
                  onSelectIncident ? () => onSelectIncident(inc) : undefined
                }
                className={`transition ${
                  isSelected ? "bg-blue-50/50" : ""
                } ${onSelectIncident ? "cursor-pointer hover:bg-slate-50" : ""}`}
              >
                <td className="px-4 py-3">
                  <p className="font-medium text-slate-900">{inc.title}</p>
                  <p className="font-mono text-xs text-slate-500">{inc.id}</p>
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={inc.severity} />
                </td>
                <td className="px-4 py-3 font-mono text-xs text-slate-700">
                  {inc.clusterId || inc.component || inc.region || "global"}
                </td>
                <td className="px-4 py-3 tabular-nums text-xs text-slate-600">
                  {inc.affectedGpus ?? 0} GPUs • {inc.affectedWorkloads ?? 0} jobs
                </td>
                <td className="px-4 py-3 text-xs text-slate-600">
                  {inc.assignee || "Unassigned"}
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={inc.status} />
                </td>
                <td
                  className="px-4 py-3"
                  onClick={(e) => e.stopPropagation()}
                >
                  <div className="flex items-center gap-2">
                    {onSelectIncident && (
                      <button
                        type="button"
                        onClick={() => onSelectIncident(inc)}
                        className="rounded-lg border border-slate-200 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                      >
                        Inspect
                      </button>
                    )}
                    {onResolveIncident && inc.status !== "RESOLVED" && (
                      <button
                        type="button"
                        onClick={() => onResolveIncident(inc)}
                        className="rounded-lg border border-emerald-200 bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-800 hover:bg-emerald-100"
                      >
                        Resolve
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            );
          })}
          {!incidents.length && (
            <tr>
              <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                No incidents match the active filters.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}