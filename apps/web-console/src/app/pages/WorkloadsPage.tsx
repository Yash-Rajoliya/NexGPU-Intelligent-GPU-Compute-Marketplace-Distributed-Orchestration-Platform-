import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { WorkloadTable, type WorkloadRow } from "../components/workloads/WorkloadTable";
import { WorkloadForm } from "../components/workloads/WorkloadForm";
import { useApi } from "../providers";

export function WorkloadsPage() {
  const api = useApi();
  const [items, setItems] = useState<WorkloadRow[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [showForm, setShowForm] = useState(false);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const result = await api<{ items: WorkloadRow[] }>("/v1/workloads");
      setItems(result.items ?? []);
    } catch (e) {
      setError((e as { message?: string }).message ?? "Unable to load workloads");
    } finally {
      setLoading(false);
    }
  }, [api]);

  useEffect(() => { void refresh(); }, [refresh]);

  return (
    <section className="space-y-5">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold">Workloads</h1>
          <p className="mt-1 text-sm text-slate-500">Submit and monitor compute jobs.</p>
        </div>
        <button onClick={() => setShowForm((v) => !v)} className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">
          {showForm ? "Close form" : "New workload"}
        </button>
      </header>
      {showForm && <WorkloadForm onCreated={() => { setShowForm(false); void refresh(); }} />}
      {error && <p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}
      {loading ? <p role="status">Loading workloads…</p> : (
        <WorkloadTable items={items} renderLink={(item) => <Link to={`/workloads/${encodeURIComponent(item.id)}`} className="text-blue-700 hover:underline">Details</Link>} />
      )}
    </section>
  );
}