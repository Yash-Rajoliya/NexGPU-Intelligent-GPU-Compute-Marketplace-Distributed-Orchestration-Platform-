import { useEffect, useState } from "react";
import {
  operatorCollection,
  operatorErrorMessage,
  type OperatorRecord,
} from "../providers";

export function ProvidersPage() {
  const [providers, setProviders] = useState<OperatorRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorCollection("/v1/operator/providers")
      .then((data) => { if (active) setProviders(data); })
      .catch((e: unknown) => { if (active) setError(operatorErrorMessage(e)); })
      .finally(() => { if (active) setLoading(false); });

    return () => { active = false; };
  }, []);

  return (
    <section>
      <h1 className="text-2xl font-bold">Providers</h1>
      <p className="mt-1 text-sm text-slate-600">
        Review registered infrastructure providers and their current status.
      </p>

      {loading && <p className="mt-4">Loading providers…</p>}
      {error && <p role="alert" className="mt-4 text-red-700">{error}</p>}

      <div className="mt-5 overflow-x-auto rounded-xl bg-white shadow-sm">
        <table className="w-full min-w-[640px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              <th className="p-3">Provider</th>
              <th className="p-3">Region</th>
              <th className="p-3">Status</th>
              <th className="p-3">Created</th>
            </tr>
          </thead>
          <tbody>
            {providers.map((provider, index) => (
              <tr key={provider.id ?? index} className="border-t">
                <td className="p-3">
                  <div className="font-medium">{provider.name ?? "Unnamed"}</div>
                  <div className="text-xs text-slate-500">{provider.id ?? "—"}</div>
                </td>
                <td className="p-3">{provider.region ?? "—"}</td>
                <td className="p-3">{provider.status ?? "UNKNOWN"}</td>
                <td className="p-3">{provider.createdAt ?? "—"}</td>
              </tr>
            ))}
            {!loading && !error && providers.length === 0 && (
              <tr><td className="p-4 text-slate-500" colSpan={4}>No providers found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}