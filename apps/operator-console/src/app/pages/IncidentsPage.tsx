import { useEffect, useState } from "react";
import {
  operatorCollection,
  operatorErrorMessage,
  type OperatorRecord,
} from "../providers";

export function IncidentsPage() {
  const [incidents, setIncidents] = useState<OperatorRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorCollection("/v1/operator/incidents")
      .then((data) => { if (active) setIncidents(data); })
      .catch((e: unknown) => { if (active) setError(operatorErrorMessage(e)); })
      .finally(() => { if (active) setLoading(false); });

    return () => { active = false; };
  }, []);

  return (
    <section>
      <h1 className="text-2xl font-bold">Incidents</h1>
      <p className="mt-1 text-sm text-slate-600">
        Operational incidents and their reported status.
      </p>

      {loading && <p className="mt-4">Loading incidents…</p>}
      {error && <p role="alert" className="mt-4 text-red-700">{error}</p>}

      <div className="mt-5 space-y-3">
        {incidents.map((incident, index) => (
          <article
            key={incident.id ?? index}
            className="rounded-xl border-l-4 border-amber-500 bg-white p-4 shadow-sm"
          >
            <div className="flex flex-wrap justify-between gap-2">
              <h2 className="font-semibold">
                {incident.name ?? String(incident.title ?? "Untitled incident")}
              </h2>
              <span className="rounded bg-amber-50 px-2 py-1 text-xs text-amber-800">
                {String(incident.status ?? "UNKNOWN")}
              </span>
            </div>
            <p className="mt-2 text-sm text-slate-600">
              {String(incident.description ?? incident.message ?? "No description provided.")}
            </p>
            <p className="mt-2 text-xs text-slate-500">
              ID: {String(incident.id ?? "—")} · Created: {String(incident.createdAt ?? "—")}
            </p>
          </article>
        ))}
        {!loading && !error && incidents.length === 0 && (
          <p className="rounded-xl bg-white p-4 text-slate-600">
            No incidents returned by the API.
          </p>
        )}
      </div>
    </section>
  );
}