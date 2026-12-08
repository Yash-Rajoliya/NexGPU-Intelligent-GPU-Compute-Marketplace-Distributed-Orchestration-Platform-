import { formatCurrency } from "../../utils/formatters";
import { Card } from "../common/Card";

export interface BillingPeriod {
  label: string;
  amount: number;
}

interface BillingChartProps {
  periods: BillingPeriod[];
  currency?: string;
  title?: string;
}

export function BillingChart({
  periods,
  currency = "USD",
  title = "Billing history",
}: BillingChartProps) {
  const max = Math.max(...periods.map((period) => period.amount), 0);

  return (
    <Card title={title}>
      {periods.length === 0 ? (
        <p className="py-8 text-center text-sm text-slate-500">No billing history available.</p>
      ) : (
        <div className="flex h-56 items-end gap-3 overflow-x-auto px-2 pt-6">
          {periods.map((period) => {
            const height = max > 0 ? Math.max((period.amount / max) * 100, 2) : 2;

            return (
              <div key={period.label} className="flex h-full min-w-12 flex-1 flex-col justify-end">
                <span className="mb-2 truncate text-center text-xs text-slate-500">
                  {formatCurrency(period.amount, currency)}
                </span>
                <div
                  className="w-full rounded-t-md bg-blue-600 transition-all"
                  style={{ height: `${height}%` }}
                  role="img"
                  aria-label={`${period.label}: ${formatCurrency(period.amount, currency)}`}
                  title={`${period.label}: ${formatCurrency(period.amount, currency)}`}
                />
                <span className="mt-2 truncate text-center text-xs text-slate-500">
                  {period.label}
                </span>
              </div>
            );
          })}
        </div>
      )}
    </Card>
  );
}