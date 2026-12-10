import { useEffect, useState, type FormEvent } from "react";
import { StatusBadge } from "../common/StatusBadge";
import type { IncidentStatus, OperatorIncident } from "../../types/incidents";

export function IncidentDetails({
  incident,
  onUpdate,
  onResolve,
  onClose,
}: {
  incident: OperatorIncident;
  onUpdate: (
    incidentId: string,
    payload: { status?: IncidentStatus; assignee?: string; note?: string },
  ) => Promise<void> | void;
  onResolve: (incidentId: string, note?: string) => Promise<void> | void;
  onClose?: () => void;
}) {
  const [status, setStatus] = useState<IncidentStatus>(incident.status);
  const [assignee, setAssignee] = useState(incident.assignee ?? "");
  const [note, setNote] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setStatus(incident.status);
    setAssignee(incident.assignee ?? "");
  }, [incident.id, incident.status, incident.assignee]);

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await onUpdate(incident.id, {
        status,
        assignee: assignee.trim() || undefined,
        note: note.trim() || undefined,
      });
      setNote("");
    } finally {
      setSaving(false);
    }
  };

  return (
    <section className="space-y-5 rounded-xl border border-slate-200 bg-white p-5">
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-100 pb-4">
        <div>
          <div className="flex flex-wrap items-center gap-2">
            <span className="font-mono text-xs text-slate-500">
              {incident.id}
            </span>
            <StatusBadge status={incident.severity} />
            <StatusBadge status={incident.status} />
          </div>
          <h2 className="mt-1 text-lg font-semibold text-slate-900">
            {incident.title}
          </h2>
          <p className="mt-1 text-sm text-slate-600">{incident.summary}</p>
        </div>

        <div className="flex items-center gap-2">
          {incident.status !== "RESOLVED" && (
            <button
              type="button"
              disabled={saving}
              onClick={async () => {
                setSaving(true);
                try {
                  await onResolve(incident.id, note.trim() || undefined);
                  setNote("");
                } finally {
                  setSaving(false);
                }
              }}
              className="rounded-lg bg-emerald-700 px-3 py-1.5 text-xs font-medium text-white hover:bg-emerald-800 disabled:opacity-60"
            >
              Resolve incident
            </button>
          )}
          {onClose && (
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
            >
              Close
            </button>
          )}
        </div>
      </div>

      <dl className="grid gap-3 text-xs sm:grid-cols-4">
        <div>
          <dt className="text-slate-500">Region / Cluster</dt>
          <dd className="mt-0.5 font-medium text-slate-900">
            {incident.region || "global"} • {incident.clusterId || "—"}
          </dd>
        </div>
        <div>
          <dt className="text-slate-500">Node / Component</dt>
          <dd className="mt-0.5 font-mono text-slate-800">
            {incident.nodeId || incident.component || "—"}
          </dd>
        </div>
        <div>
          <dt className="text-slate-500">Impact</dt>
          <dd className="mt-0.5 tabular-nums text-slate-800">
            {incident.affectedGpus ?? 0} GPUs • {incident.affectedWorkloads ?? 0}{" "}
            jobs
          </dd>
        </div>
        <div>
          <dt className="text-slate-500">Updated</dt>
          <dd className="mt-0.5 font-mono text-slate-700">
            {incident.updatedAt}
          </dd>
        </div>
      </dl>

      <form
        onSubmit={handleSave}
        className="grid gap-3 border-t border-slate-100 pt-4 sm:grid-cols-3"
      >
        <div>
          <label
            htmlFor={`inc-status-${incident.id}`}
            className="mb-1 block text-xs font-medium text-slate-700"
          >
            Status
          </label>
          <select
            id={`inc-status-${incident.id}`}
            value={status}
            onChange={(e) => setStatus(e.target.value as IncidentStatus)}
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900"
          >
            <option value="OPEN">OPEN</option>
            <option value="INVESTIGATING">INVESTIGATING</option>
            <option value="MITIGATED">MITIGATED</option>
            <option value="RESOLVED">RESOLVED</option>
          </select>
        </div>

        <div>
          <label
            htmlFor={`inc-assignee-${incident.id}`}
            className="mb-1 block text-xs font-medium text-slate-700"
          >
            Assignee
          </label>
          <input
            id={`inc-assignee-${incident.id}`}
            type="text"
            value={assignee}
            onChange={(e) => setAssignee(e.target.value)}
            placeholder="sre-oncall@dgcm.local"
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900"
          />
        </div>

        <div>
          <label
            htmlFor={`inc-note-${incident.id}`}
            className="mb-1 block text-xs font-medium text-slate-700"
          >
            Mitigation note
          </label>
          <div className="flex gap-2">
            <input
              id={`inc-note-${incident.id}`}
              type="text"
              value={note}
              onChange={(e) => setNote(e.target.value)}
              placeholder="Drained unhealthy node…"
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900"
            />
            <button
              type="submit"
              disabled={saving}
              className="shrink-0 rounded-lg bg-slate-900 px-3 py-2 text-xs font-medium text-white hover:bg-slate-800 disabled:opacity-60"
            >
              {saving ? "Saving…" : "Update"}
            </button>
          </div>
        </div>
      </form>

      {incident.timeline && incident.timeline.length > 0 && (
        <div className="border-t border-slate-100 pt-4">
          <h3 className="text-xs font-semibold uppercase tracking-wide text-slate-500">
            Incident timeline
          </h3>
          <ul className="mt-2 space-y-2 text-xs">
            {incident.timeline.map((ev) => (
              <li
                key={ev.id}
                className="flex flex-wrap items-baseline justify-between gap-2 rounded-lg bg-slate-50 px-3 py-2"
              >
                <span className="text-slate-800">
                  <strong className="font-medium">{ev.actor}:</strong>{" "}
                  {ev.message}
                </span>
                <span className="font-mono text-slate-500">{ev.timestamp}</span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </section>
  );
}