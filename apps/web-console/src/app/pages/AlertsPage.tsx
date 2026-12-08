import { useEffect, useState } from "react";
import { useApi } from "../providers";

type AlertItem = {
  id: string;
  title: string;
  message: string;
  severity: "INFO" | "WARNING" | "CRITICAL" | string;
  createdAt: string;
  acknowledged: boolean;
};

export function AlertsPage() {
  const api = useApi();
  const [items, setItems] = useState<AlertItem[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: AlertItem[] }>("/v1/alerts")
      .then((result) => active && setItems(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load alerts"));
    return () => { active = false; };
  }, [api]);

  const acknowledge = async (id: string) => {
    try {
      await api(`/v1/alerts/${encodeURIComponent(id)}/acknowledge`, { method: "POST" });
      setItems((current) => current.map((item) => item.id === id ? { ...item, acknowledged: true } : item));
    } catch (e) {
      setError((e as { message?: string }).message ?? "Unable to acknowledge alert");
    }
  };

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">Alerts</h1>
        <p className="mt-1 text-sm text-slate-500">Operational and workload notifications.</p>
      </header>
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <div className="space-y-3">
        {items.map((item) => (
          <article key={item.id} className="flex flex-wrap items-start justify-between gap-4 rounded-xl border bg-white p-4">
            <div>
              <p className="font-medium">{item.title}</p>
              <p className="mt-1 text-sm text-slate-600">{item.message}</p>
              <p className="mt-2 text-xs text-slate-500">{item.severity} · {new Date(item.createdAt).toLocaleString()}</p>
            </div>
            {!item.acknowledged && <button onClick={() => void acknowledge(item.id)} className="rounded-lg border px-3 py-2 text-sm">Acknowledge</button>}
            {item.acknowledged && <span className="text-sm text-slate-500">Acknowledged</span>}
          </article>
        ))}
        {!items.length && <p className="rounded-xl border bg-white p-8 text-center text-slate-500">No alerts found.</p>}
      </div>
    </section>
  );
}