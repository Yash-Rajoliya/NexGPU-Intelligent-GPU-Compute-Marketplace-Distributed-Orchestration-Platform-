import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useApi } from "../providers";

type DashboardData = {
  runningWorkloads: number;
  pendingWorkloads: number;
  availableGpus: number;
  monthlySpend: number;
};

const empty: DashboardData = {
  runningWorkloads: 0,
  pendingWorkloads: 0,
  availableGpus: 0,
  monthlySpend: 0,
};

export function DashboardPage() {
  const api = useApi();
  const [data, setData] = useState<DashboardData>(empty);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<DashboardData>("/v1/dashboard/summary")
      .then((result) => active && setData(result))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load dashboard"))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, [api]);

  const cards = [
    ["Running workloads", data.runningWorkloads, "/workloads"],
    ["Pending workloads", data.pendingWorkloads, "/workloads"],
    ["Available GPUs", data.availableGpus, "/capacity"],
    ["Month-to-date spend", `$${data.monthlySpend.toLocaleString()}`, "/billing"],
  ] as const;

  return (
    <section className="space-y-6">
      <header>
        <h1 className="text-2xl font-semibold text-slate-900">Dashboard</h1>
        <p className="mt-1 text-sm text-slate-500">
          Overview of your workloads, GPU capacity, and compute spend.
        </p>
      </header>

      {error && <p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}
      {loading ? (
        <p role="status">Loading dashboard…</p>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {cards.map(([label, value, href]) => (
            <Link key={label} to={href} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm hover:border-slate-300">
              <p className="text-sm text-slate-500">{label}</p>
              <p className="mt-3 text-3xl font-semibold text-slate-900">{value}</p>
            </Link>
          ))}
        </div>
      )}

      <div className="rounded-xl border border-slate-200 bg-white p-5">
        <h2 className="font-semibold text-slate-900">Quick actions</h2>
        <div className="mt-4 flex flex-wrap gap-3">
          <Link className="rounded-lg bg-slate-900 px-4 py-2 text-sm text-white" to="/workloads">View workloads</Link>
          <Link className="rounded-lg border border-slate-300 px-4 py-2 text-sm" to="/marketplace">Explore marketplace</Link>
          <Link className="rounded-lg border border-slate-300 px-4 py-2 text-sm" to="/billing">View billing</Link>
        </div>
      </div>
    </section>
  );
}