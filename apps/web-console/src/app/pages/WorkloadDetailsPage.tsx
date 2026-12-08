import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { useApi } from "../providers";
import { WorkloadStatus } from "../components/workloads/WorkloadStatus";
import { WorkloadMetrics } from "../components/workloads/WorkloadMetrics";

type Workload = {
  id: string;
  name: string;
  status: string;
  gpuCount: number;
  createdAt: string;
  image?: string;
  command?: string;
  errorMessage?: string;
};

export function WorkloadDetailsPage() {
  const { workloadId = "" } = useParams();
  const api = useApi();
  const [workload, setWorkload] = useState<Workload | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<Workload>(`/v1/workloads/${encodeURIComponent(workloadId)}`)
      .then((result) => active && setWorkload(result))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load workload"));
    return () => { active = false; };
  }, [api, workloadId]);

  if (error) return <p role="alert" className="text-red-700">{error}</p>;
  if (!workload) return <p role="status">Loading workload details…</p>;

  return (
    <section className="space-y-5">
      <Link to="/workloads" className="text-sm text-blue-700 hover:underline">← All workloads</Link>
      <header>
        <div className="flex flex-wrap items-center gap-3">
          <h1 className="text-2xl font-semibold">{workload.name || workload.id}</h1>
          <WorkloadStatus status={workload.status} />
        </div>
        <p className="mt-1 text-sm text-slate-500">ID: {workload.id}</p>
      </header>
      <div className="grid gap-4 md:grid-cols-2">
        <div className="rounded-xl border bg-white p-5">
          <h2 className="font-semibold">Configuration</h2>
          <dl className="mt-4 space-y-3 text-sm">
            <div><dt className="text-slate-500">GPU count</dt><dd>{workload.gpuCount}</dd></div>
            <div><dt className="text-slate-500">Created</dt><dd>{new Date(workload.createdAt).toLocaleString()}</dd></div>
            <div><dt className="text-slate-500">Image</dt><dd className="break-all">{workload.image || "—"}</dd></div>
            <div><dt className="text-slate-500">Command</dt><dd className="break-all">{workload.command || "—"}</dd></div>
          </dl>
        </div>
        <div className="rounded-xl border bg-white p-5">
          <h2 className="font-semibold">Execution metrics</h2>
          <WorkloadMetrics workloadId={workload.id} />
        </div>
      </div>
      {workload.errorMessage && <p role="alert" className="rounded-lg bg-red-50 p-3 text-red-700">{workload.errorMessage}</p>}
    </section>
  );
}