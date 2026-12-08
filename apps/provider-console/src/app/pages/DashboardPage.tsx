import { useEffect, useState } from "react";
import { apiRequest } from "../services/api";
import { Card } from "../components/common/Card";
import { LoadingState } from "../components/common/LoadingState";
import { ErrorState } from "../components/common/ErrorState";
import { formatCurrency, formatNumber } from "../utils/formatters";

interface DashboardSummary {
  totalGpus: number;
  availableGpus: number;
  activeWorkloads: number;
  currentPeriodEarnings: number;
  currency: string;
}

export function DashboardPage() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();

    apiRequest<DashboardSummary>("/v1/providers/me/dashboard", {
      signal: controller.signal,
    })
      .then(setSummary)
      .catch((err: unknown) => {
        if (!controller.signal.aborted) {
          setError(err instanceof Error ? err.message : "Unable to load dashboard.");
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });

    return () => controller.abort();
  }, []);

  if (loading) return <LoadingState label="Loading provider dashboard…" />;
  if (error) return <ErrorState message={error} />;

  const metrics = [
    { label: "Registered GPUs", value: formatNumber(summary?.totalGpus ?? 0) },
    { label: "Available GPUs", value: formatNumber(summary?.availableGpus ?? 0) },
    { label: "Active workloads", value: formatNumber(summary?.activeWorkloads ?? 0) },
    {
      label: "Period earnings",
      value: formatCurrency(summary?.currentPeriodEarnings ?? 0, summary?.currency ?? "USD"),
    },
  ];

  return (
    <div className="space-y-6">
      <header>
        <h1 className="page-title">Provider dashboard</h1>
        <p className="page-description">Monitor capacity, active workloads, and earnings.</p>
      </header>
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {metrics.map((metric) => (
          <Card key={metric.label}>
            <p className="text-sm text-slate-500">{metric.label}</p>
            <p className="mt-2 text-2xl font-semibold text-slate-900">{metric.value}</p>
          </Card>
        ))}
      </div>
    </div>
  );
}