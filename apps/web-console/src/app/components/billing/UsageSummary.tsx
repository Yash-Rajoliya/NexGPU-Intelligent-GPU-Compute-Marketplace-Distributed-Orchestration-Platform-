import { useEffect, useState } from "react";
import { useApi } from "../../providers";

type Summary = {
  totalGpuSeconds: number;
  totalAmount: number;
  currency: string;
  periodStart?: string;
  periodEnd?: string;
};

export function UsageSummary() {
  const api = useApi();
  const [summary, setSummary] = useState<Summary | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<Summary>("/v1/billing/usage/summary")
      .then((result) => active && setSummary(result))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Usage summary unavailable"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="grid gap-4 sm:grid-cols-2">
      <article className="rounded-xl border bg-white p-5">
        <p className="text-sm text-slate-500">GPU time in current period</p>
        {error ? <p className="mt-3 text-sm text-slate-500">{error}</p> : (
          <p className="mt-3 text-2xl font-semibold tabular-nums">
            {summary ? `${(summary.totalGpuSeconds / 3600).toFixed(2)} GPU-hours` : "Loading…"}
          </p>
        )}
        {summary?.periodStart && summary.periodEnd && (
          <p className="mt-2 text-xs text-slate-500">
            {new Date(summary.periodStart).toLocaleDateString()} – {new Date(summary.periodEnd).toLocaleDateString()}
          </p>
        )}
      </article>
      <article className="rounded-xl border bg-white p-5">
        <p className="text-sm text-slate-500">Usage charges in current period</p>
        <p className="mt-3 text-2xl font-semibold tabular-nums">
          {summary ? `${summary.currency} ${summary.totalAmount.toFixed(2)}` : "—"}
        </p>
        <p className="mt-2 text-xs text-slate-500">Final charges depend on the posted billing records and invoice state.</p>
      </article>
    </section>
  );
}