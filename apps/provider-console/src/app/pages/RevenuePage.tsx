import { useEffect, useState } from "react";
import { apiRequest } from "../services/api";
import { RevenueChart, type RevenuePeriod } from "../components/revenue/RevenueChart";
import { EarningsTable, type Earning } from "../components/revenue/EarningsTable";
import { Card } from "../components/common/Card";
import { LoadingState } from "../components/common/LoadingState";
import { ErrorState } from "../components/common/ErrorState";
import { formatCurrency } from "../utils/formatters";

interface RevenueResponse {
  currency: string;
  totalEarnings: number;
  periods: RevenuePeriod[];
  earnings: Earning[];
}

export function RevenuePage() {
  const [data, setData] = useState<RevenueResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();

    apiRequest<RevenueResponse>("/v1/providers/me/revenue", { signal: controller.signal })
      .then(setData)
      .catch((err: unknown) => {
        if (!controller.signal.aborted) {
          setError(err instanceof Error ? err.message : "Unable to load revenue.");
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });

    return () => controller.abort();
  }, []);

  if (loading) return <LoadingState label="Loading earnings…" />;
  if (error) return <ErrorState message={error} />;

  return (
    <div className="space-y-6">
      <header>
        <h1 className="page-title">Revenue and earnings</h1>
        <p className="page-description">Review marketplace earnings and settlement history.</p>
      </header>
      <Card title="Total earnings">
        <p className="text-3xl font-semibold text-slate-900">
          {formatCurrency(data?.totalEarnings ?? 0, data?.currency ?? "USD")}
        </p>
      </Card>
      <RevenueChart periods={data?.periods ?? []} currency={data?.currency ?? "USD"} />
      <EarningsTable earnings={data?.earnings ?? []} currency={data?.currency ?? "USD"} />
    </div>
  );
}