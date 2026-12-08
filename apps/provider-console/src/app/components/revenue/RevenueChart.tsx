import { formatCurrency } from "../../utils/formatters";
import { Card } from "../common/Card";

export interface RevenuePeriod {
  label: string;
  amount: number;
}

interface RevenueChartProps {
  periods: RevenuePeriod[];
  currency: string;
}

export function RevenueChart({ periods, currency }: RevenueChartProps) {
  const maxAmount = Math.max(0, ...periods.map((period) => period.amount));

  return (
    <Card title="Earnings over time">
      {periods.length === 0 ? (
        <p className="py-8 text-center text-sm text-slate-500">No revenue history available.</p>
      ) : (
        <div className="flex h-56 items-end gap-3 overflow-x-auto px-2 pt-6">
          {periods.map((period) => {
            const height = maxAmount > 0
              ? Math.max(2, (period.amount / maxAmount) * 100)
              : 2;

            return (
              <div key={period.label} className="flex h-full min-w-14 flex-1 flex-col justify-end">
                <span className="mb-2 truncate text-center text-xs text-slate-500">
                  {formatCurrency(period.amount, currency)}
                </span>
                <div
                  className="w-full rounded-t-md bg-emerald-600"
                  style={{ height: `${height}%` }}
                  role="img"
                  aria-label={`${period.label}: ${formatCurrency(period.amount, currency)}`}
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