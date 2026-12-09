import { useEffect, useState } from "react";
import {
  operatorCollection,
  operatorErrorMessage,
  type OperatorRecord,
} from "../providers";

export function AuditLogsPage() {
  const [logs, setLogs] = useState<OperatorRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorCollection("/v1/operator/audit-logs")
      .then((data) => { if (active) setLogs(data); })
      .catch((e: unknown) => { if (active) setError(operatorErrorMessage(e)); })
      .finally(() => { if (active) setLoading(false); });

    return () => { active = false; };
  }, []);

  return (
    <section>
      <h1 className="text-2xl font-bold">Audit logs</h1>
      <p className="mt-1 text-sm text-slate-600">
        Review recorded administrative and platform actions.
      </p>

      {loading && <p className="mt-4">Loading audit logs…</p>}
      {error && <p role="alert" className="mt-4 text-red-700">{error}</p>}

      <div className="mt-5 overflow-x-auto rounded-xl bg-white shadow-sm">
        <table className="w-full min-w-[760px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="p-3">Time</th>
              <th className="p-3">Actor</th>
              <th className="p-3">Action</th>
              <th className="p-3">Resource</th>
              <th className="p-3">Result</th>
            </tr>
          </thead>
          <tbody>
            {logs.map((log, index) => (
              <tr key={log.id ?? index} className="border-t align-top">
                <td className="p-3 whitespace-nowrap">
                  {String(log.createdAt ?? log.timestamp ?? "—")}
                </td>
                <td className="p-3">
                  {String(log.actorEmail ?? log.actorId ?? "—")}
                </td>
                <td className="p-3">
                  {String(log.action ?? log.eventType ?? "—")}
                </td>
                <td className="p-3">
                  {String(log.resourceType ?? "—")}{" "}
                  {String(log.resourceId ?? "")}
                </td>
                <td className="p-3">{String(log.result ?? log.status ?? "—")}</td>
              </tr>
            ))}
            {!loading && !error && logs.length === 0 && (
              <tr><td className="p-4 text-slate-500" colSpan={5}>No audit entries found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}