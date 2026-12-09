import { useEffect, useState } from "react";
import {
  operatorCollection,
  operatorErrorMessage,
  type OperatorRecord,
} from "../providers";

export function WorkloadsPage() {
  const [workloads, setWorkloads] = useState<OperatorRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorCollection("/v1/operator/workloads")
      .then((data) => { if (active) setWorkloads(data); })
      .catch((e: unknown) => { if (active) setError(operatorErrorMessage(e)); })
      .finally(() => { if (active) setLoading(false); });

    return () => { active = false; };
  }, []);

  return (
    <section>
      <h1 className="text-2xl font-bold">Workloads</h1>
      <p className="mt-1 text-sm text-slate-600">
        Platform-wide workload execution status.
      </p>

      {loading && <p className="mt-4">Loading workloads…</p>}
      {error && <p role="alert" className="mt-4 text-red-700">{error}</p>}

      <div className="mt-5 overflow-x-auto rounded-xl bg-white shadow-sm">
        <table className="w-full min-w-[720px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="p-3">Workload</th>
              <th className="p-3">Tenant</th>
              <th className="p-3">Status</th>
              <th className="p-3">Cluster</th>
              <th className="p-3">Created</th>
            </tr>
          </thead>
          <tbody>
            {workloads.map((workload, index) => (
              <tr key={workload.id ?? index} className="border-t">
                <td className="p-3">
                  <div className="font-medium">{workload.name ?? "Unnamed workload"}</div>
                  <div className="text-xs text-slate-500">{workload.id ?? "—"}</div>
                </td>
                <td className="p-3">{String(workload.tenantId ?? "—")}</td>
                <td className="p-3">{workload.status ?? "UNKNOWN"}</td>
                <td className="p-3">{String(workload.clusterId ?? "—")}</td>
                <td className="p-3">{workload.createdAt ?? "—"}</td>
              </tr>
            ))}
            {!loading && !error && workloads.length === 0 && (
              <tr><td className="p-4 text-slate-500" colSpan={5}>No workloads found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}