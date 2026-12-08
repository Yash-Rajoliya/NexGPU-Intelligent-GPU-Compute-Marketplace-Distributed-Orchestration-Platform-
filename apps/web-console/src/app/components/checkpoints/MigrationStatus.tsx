import { useEffect, useState } from "react";
import { useApi } from "../../providers";

type Migration = {
  id: string;
  workloadId: string;
  sourceClusterId: string;
  targetClusterId: string;
  status: string;
  createdAt: string;
};

export function MigrationStatus() {
  const api = useApi();
  const [items, setItems] = useState<Migration[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: Migration[] }>("/v1/checkpoints/migrations")
      .then((result) => active && setItems(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Migration status unavailable"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="rounded-xl border bg-white p-5">
      <h2 className="font-semibold">Recent migrations</h2>
      {error && <p className="mt-3 text-sm text-slate-500">{error}</p>}
      <div className="mt-3 space-y-3">
        {items.map((item) => (
          <article key={item.id} className="rounded-lg border p-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <p className="font-medium">{item.workloadId}</p>
              <span className="rounded-full bg-slate-100 px-2.5 py-1 text-xs">{item.status}</span>
            </div>
            <p className="mt-2 break-all text-xs text-slate-500">
              {item.sourceClusterId} → {item.targetClusterId}
            </p>
            <p className="mt-1 text-xs text-slate-500">{new Date(item.createdAt).toLocaleString()}</p>
          </article>
        ))}
        {!items.length && !error && <p className="text-sm text-slate-500">No migrations found.</p>}
      </div>
    </section>
  );
}