import { useEffect, useState } from "react";
import {
  operatorCollection,
  operatorErrorMessage,
  type OperatorRecord,
} from "../providers";

export function ClustersPage() {
  const [clusters, setClusters] = useState<OperatorRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorCollection("/v1/operator/clusters")
      .then((data) => { if (active) setClusters(data); })
      .catch((e: unknown) => { if (active) setError(operatorErrorMessage(e)); })
      .finally(() => { if (active) setLoading(false); });

    return () => { active = false; };
  }, []);

  return (
    <section>
      <h1 className="text-2xl font-bold">Clusters</h1>
      <p className="mt-1 text-sm text-slate-600">
        Cross-provider cluster inventory and health.
      </p>

      {loading && <p className="mt-4">Loading clusters…</p>}
      {error && <p role="alert" className="mt-4 text-red-700">{error}</p>}

      <div className="mt-5 overflow-x-auto rounded-xl bg-white shadow-sm">
        <table className="w-full min-w-[640px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="p-3">Cluster</th>
              <th className="p-3">Provider</th>
              <th className="p-3">Region</th>
              <th className="p-3">GPUs</th>
              <th className="p-3">Status</th>
            </tr>
          </thead>
          <tbody>
            {clusters.map((cluster, index) => (
              <tr key={cluster.id ?? index} className="border-t">
                <td className="p-3">{cluster.name ?? cluster.id ?? "—"}</td>
                <td className="p-3">{String(cluster.providerId ?? "—")}</td>
                <td className="p-3">{cluster.region ?? "—"}</td>
                <td className="p-3">
                  {String(cluster.gpuCount ?? "—")} total /{" "}
                  {String(cluster.availableGpuCount ?? "—")} available
                </td>
                <td className="p-3">{cluster.status ?? "UNKNOWN"}</td>
              </tr>
            ))}
            {!loading && !error && clusters.length === 0 && (
              <tr><td className="p-4 text-slate-500" colSpan={5}>No clusters found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}