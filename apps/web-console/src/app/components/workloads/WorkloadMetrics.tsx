import { useEffect, useState } from "react";
import { useApi } from "../../providers";

type Metrics = {
  runtimeSeconds?: number;
  gpuUtilizationPercent?: number;
  gpuMemoryUsedMiB?: number;
  gpuMemoryTotalMiB?: number;
  cpuUtilizationPercent?: number;
};

export function WorkloadMetrics({ workloadId }: { workloadId: string }) {
  const api = useApi();
  const [metrics, setMetrics] = useState<Metrics | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<Metrics>(`/v1/workloads/${encodeURIComponent(workloadId)}/metrics`)
      .then((data) => active && setMetrics(data))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Metrics unavailable"));
    return () => { active = false; };
  }, [api, workloadId]);

  if (error) return <p className="mt-3 text-sm text-slate-500">{error}</p>;
  if (!metrics) return <p role="status" className="mt-3 text-sm text-slate-500">Loading metrics…</p>;

  const rows: [string, string][] = [
    ["Runtime", `${metrics.runtimeSeconds ?? 0} s`],
    ["GPU utilization", `${metrics.gpuUtilizationPercent ?? 0}%`],
    ["GPU memory", `${metrics.gpuMemoryUsedMiB ?? 0} / ${metrics.gpuMemoryTotalMiB ?? 0} MiB`],
    ["CPU utilization", `${metrics.cpuUtilizationPercent ?? 0}%`],
  ];

  return (
    <dl className="mt-4 space-y-3 text-sm">
      {rows.map(([label, value]) => (
        <div key={label} className="flex justify-between gap-4">
          <dt className="text-slate-500">{label}</dt><dd className="font-medium tabular-nums">{value}</dd>
        </div>
      ))}
    </dl>
  );
}