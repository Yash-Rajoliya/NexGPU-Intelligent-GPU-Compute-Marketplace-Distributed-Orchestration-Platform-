import { useEffect, useState } from "react";
import {
  operatorErrorMessage,
  operatorRequest,
} from "../providers";

interface DashboardSummary {
  providers: number;
  clusters: number;
  totalGpus: number;
  allocatedGpus: number;
  runningWorkloads: number;
  openIncidents: number;
  servicesHealthy: number;
  servicesTotal: number;
}

const emptySummary: DashboardSummary = {
  providers: 0,
  clusters: 0,
  totalGpus: 0,
  allocatedGpus: 0,
  runningWorkloads: 0,
  openIncidents: 0,
  servicesHealthy: 0,
  servicesTotal: 0,
};

export function DashboardPage() {
  const [summary, setSummary] = useState(emptySummary);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorRequest<DashboardSummary>("/v1/operator/dashboard")
      .then((data) => {
        if (active) setSummary({ ...emptySummary, ...data });
      })
      .catch((e: unknown) => {
        if (active) setError(operatorErrorMessage(e));
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => { active = false; };
  }, []);

  const cards = [
    ["Providers", summary.providers],
    ["Clusters", summary.clusters],
    ["Total GPUs", summary.totalGpus],
    ["Allocated GPUs", summary.allocatedGpus],
    ["Running workloads", summary.runningWorkloads],
    ["Open incidents", summary.openIncidents],
    ["Healthy services", `${summary.servicesHealthy}/${summary.servicesTotal}`],
  ];

  return (
    <section>
      <h1 className="text-2xl font-bold">Operations dashboard</h1>
      <p className="mt-1 text-sm text-slate-600">
        Current platform overview from the operator API.
      </p>

      {loading && <p className="mt-5">Loading platform summary…</p>}
      {error && (
        <p role="alert" className="mt-5 rounded bg-red-50 p-3 text-red-700">
          Dashboard data could not be loaded: {error}
        </p>
      )}

      <div className="mt-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {cards.map(([label, value]) => (
          <article key={label} className="rounded-xl bg-white p-5 shadow-sm">
            <p className="text-sm text-slate-500">{label}</p>
            <p className="mt-2 text-3xl font-semibold">
              {loading ? "—" : value}
            </p>
          </article>
        ))}
      </div>
    </section>
  );
}