import { StatusBadge } from "../components/common/StatusBadge";

interface PayoutEntry {
  id: string;
  period: string;
  gpuHours: number;
  grossUsd: number;
  platformFeeUsd: number;
  netUsd: number;
  status: "SETTLED" | "PENDING";
}

const PAYOUTS: PayoutEntry[] = [
  {
    id: "po-2026-12-w1",
    period: "Dec 01 – Dec 07, 2026",
    gpuHours: 1420.5,
    grossUsd: 5397.9,
    platformFeeUsd: 269.9,
    netUsd: 5128.0,
    status: "SETTLED",
  },
  {
    id: "po-2026-12-w2",
    period: "Dec 08 – Dec 09, 2026 (MTD)",
    gpuHours: 418.25,
    grossUsd: 1610.26,
    platformFeeUsd: 80.51,
    netUsd: 1529.75,
    status: "PENDING",
  },
];

export function EarningsPage() {
  const totalNet = PAYOUTS.reduce((sum, p) => sum + p.netUsd, 0);
  const totalHours = PAYOUTS.reduce((sum, p) => sum + p.gpuHours, 0);

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
          Provider earnings
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Track metered GPU compute revenue, marketplace fees, and settlement payouts.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-3">
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs text-slate-500">Net earnings (tracked)</p>
          <p className="mt-2 text-2xl font-semibold tabular-nums text-slate-900">
            ${totalNet.toLocaleString("en-US", { minimumFractionDigits: 2 })}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs text-slate-500">Metered GPU-hours</p>
          <p className="mt-2 text-2xl font-semibold tabular-nums text-slate-900">
            {totalHours.toLocaleString("en-US", { minimumFractionDigits: 2 })} hrs
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-xs text-slate-500">Marketplace take rate</p>
          <p className="mt-2 text-2xl font-semibold tabular-nums text-slate-900">
            5.0%
          </p>
        </div>
      </div>

      <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
        <table className="w-full min-w-[700px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {[
                "Settlement ID",
                "Billing window",
                "GPU-hours",
                "Gross",
                "Fee",
                "Net payout",
                "Status",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {PAYOUTS.map((payout) => (
              <tr key={payout.id}>
                <td className="px-4 py-3 font-mono text-xs text-slate-900">
                  {payout.id}
                </td>
                <td className="px-4 py-3 text-slate-700">{payout.period}</td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  {payout.gpuHours.toFixed(2)}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  ${payout.grossUsd.toFixed(2)}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-500">
                  -${payout.platformFeeUsd.toFixed(2)}
                </td>
                <td className="px-4 py-3 font-semibold tabular-nums text-slate-900">
                  ${payout.netUsd.toFixed(2)}
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={payout.status} />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}