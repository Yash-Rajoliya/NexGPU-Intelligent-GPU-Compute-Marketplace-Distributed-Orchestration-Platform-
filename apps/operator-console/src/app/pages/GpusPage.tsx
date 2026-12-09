import { useEffect, useState } from "react";
import {
  operatorCollection,
  operatorErrorMessage,
  type OperatorRecord,
} from "../providers";

export function GpusPage() {
  const [gpus, setGpus] = useState<OperatorRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorCollection("/v1/operator/gpus")
      .then((data) => { if (active) setGpus(data); })
      .catch((e: unknown) => { if (active) setError(operatorErrorMessage(e)); })
      .finally(() => { if (active) setLoading(false); });

    return () => { active = false; };
  }, []);

  return (
    <section>
      <h1 className="text-2xl font-bold">GPU inventory</h1>
      <p className="mt-1 text-sm text-slate-600">
        Inventory and reported health across registered clusters.
      </p>

      {loading && <p className="mt-4">Loading GPU inventory…</p>}
      {error && <p role="alert" className="mt-4 text-red-700">{error}</p>}

      <div className="mt-5 overflow-x-auto rounded-xl bg-white shadow-sm">
        <table className="w-full min-w-[700px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="p-3">GPU</th>
              <th className="p-3">Cluster</th>
              <th className="p-3">Model</th>
              <th className="p-3">Memory</th>
              <th className="p-3">Health</th>
              <th className="p-3">Allocation</th>
            </tr>
          </thead>
          <tbody>
            {gpus.map((gpu, index) => (
              <tr key={gpu.id ?? index} className="border-t">
                <td className="p-3">{gpu.name ?? gpu.id ?? "—"}</td>
                <td className="p-3">{String(gpu.clusterId ?? "—")}</td>
                <td className="p-3">{String(gpu.model ?? "—")}</td>
                <td className="p-3">
                  {gpu.memoryMiB == null ? "—" : `${String(gpu.memoryMiB)} MiB`}
                </td>
                <td className="p-3">{String(gpu.health ?? "UNKNOWN")}</td>
                <td className="p-3">{gpu.allocated === true ? "Allocated" : "Available / unknown"}</td>
              </tr>
            ))}
            {!loading && !error && gpus.length === 0 && (
              <tr><td className="p-4 text-slate-500" colSpan={6}>No GPUs found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}