import { useEffect, useState } from "react";
import { useApi } from "../providers";

type UsageRecord = {
  id: string;
  workloadId: string;
  gpuSeconds: number;
  amount: number;
  currency: string;
  createdAt: string;
};

export function UsagePage() {
  const api = useApi();
  const [items, setItems] = useState<UsageRecord[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: UsageRecord[] }>("/v1/billing/usage")
      .then((result) => active && setItems(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load usage"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">Usage</h1>
        <p className="mt-1 text-sm text-slate-500">Usage records returned by the billing service.</p>
      </header>
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <div className="overflow-x-auto rounded-xl border bg-white">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>{["Workload", "GPU seconds", "Amount", "Recorded"].map((x) => <th key={x} className="px-4 py-3 font-medium">{x}</th>)}</tr>
          </thead>
          <tbody className="divide-y">
            {items.map((item) => (
              <tr key={item.id}>
                <td className="px-4 py-3">{item.workloadId}</td>
                <td className="px-4 py-3">{item.gpuSeconds.toLocaleString()}</td>
                <td className="px-4 py-3">{item.currency} {item.amount.toFixed(2)}</td>
                <td className="px-4 py-3">{new Date(item.createdAt).toLocaleString()}</td>
              </tr>
            ))}
            {!items.length && <tr><td colSpan={4} className="px-4 py-8 text-center text-slate-500">No usage records found.</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}