import { useMemo } from "react";
import { useRevenue } from "../hooks/useRevenue";
import { StatusBadge } from "../components/common/StatusBadge";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function EarningsPage() {
  const { summary, payouts, series, loading, error, refresh } = useRevenue();

  const computed = useMemo(() => {
    const payoutHours = payouts.reduce(
      (sum, p) => sum + (Number.isFinite(p.gpuHours) ? Math.max(0, p.gpuHours) : 0),
      0,
    );
    const payoutGross = payouts.reduce(
      (sum, p) => sum + (Number.isFinite(p.grossUsd) ? Math.max(0, p.grossUsd) : 0),
      0,
    );
    const payoutFee = payouts.reduce(
      (sum, p) =>
        sum + (Number.isFinite(p.platformFeeUsd) ? Math.max(0, p.platformFeeUsd) : 0),
      0,
    );
    const payoutNet = payouts.reduce((sum, p) => {
      const explicitNet = Number.isFinite(p.netUsd)
        ? p.netUsd
        : p.grossUsd - p.platformFeeUsd;
      return sum + Math.max(0, explicitNet);
    }, 0);

    const seriesHours = series.reduce(
      (sum, pt) => sum + (Number.isFinite(pt.gpuHours) ? Math.max(0, pt.gpuHours) : 0),
      0,
    );

    const grossRevenue = summary?.grossRevenueUsd ?? payoutGross;
    const platformFee =
      summary?.platformFeeUsd ??
      (payoutFee > 0 ? payoutFee : Number((grossRevenue * 0.05).toFixed(2)));
    const netEarnings =
      summary?.netEarningsUsd ??
      (payoutNet > 0 ? payoutNet : Math.max(0, grossRevenue - platformFee));
    const totalHours =
      summary?.totalGpuHours ?? (payoutHours > 0 ? payoutHours : seriesHours);
    const pendingPayout =
      summary?.pendingPayoutUsd ??
      payouts
        .filter((p) => p.status === "PENDING" || p.status === "PROCESSING")
        .reduce(
          (sum, p) =>
            sum +
            Math.max(
              0,
              Number.isFinite(p.netUsd)
                ? p.netUsd
                : p.grossUsd - p.platformFeeUsd,
            ),
          0,
        );
    const effectiveTakeRate =
      typeof summary?.takeRatePct === "number"
        ? summary.takeRatePct
        : grossRevenue > 0
          ? (platformFee / grossRevenue) * 100
          : 5.0;

    return {
      grossRevenue,
      platformFee,
      netEarnings,
      pendingPayout,
      totalHours,
      effectiveTakeRate,
    };
  }, [summary, payouts, series]);

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Provider earnings
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Reconcile metered GPU compute revenue, marketplace fees, pending balances, and payouts.
          </p>
        </div>

        <button
          type="button"
          onClick={() => void refresh()}
          className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
        >
          Refresh
        </button>
      </div>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}

      {loading ? (
        <Loading label="Loading earnings and payouts…" rows={3} />
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <div className="rounded-xl border border-slate-200 bg-white p-5">
              <p className="text-xs text-slate-500">Net earnings</p>
              <p className="mt-2 text-2xl font-semibold tabular-nums text-slate-900">
                $
                {computed.netEarnings.toLocaleString("en-US", {
                  minimumFractionDigits: 2,
                  maximumFractionDigits: 2,
                })}
              </p>
              <p className="mt-1 text-xs tabular-nums text-slate-500">
                Gross ${computed.grossRevenue.toFixed(2)} • Fee -$
                {computed.platformFee.toFixed(2)}
              </p>
            </div>

            <div className="rounded-xl border border-slate-200 bg-white p-5">
              <p className="text-xs text-slate-500">Pending payout</p>
              <p className="mt-2 text-2xl font-semibold tabular-nums text-slate-900">
                $
                {computed.pendingPayout.toLocaleString("en-US", {
                  minimumFractionDigits: 2,
                  maximumFractionDigits: 2,
                })}
              </p>
            </div>

            <div className="rounded-xl border border-slate-200 bg-white p-5">
              <p className="text-xs text-slate-500">Metered GPU-hours</p>
              <p className="mt-2 text-2xl font-semibold tabular-nums text-slate-900">
                {computed.totalHours.toLocaleString("en-US", {
                  minimumFractionDigits: 2,
                  maximumFractionDigits: 2,
                })}{" "}
                hrs
              </p>
            </div>

            <div className="rounded-xl border border-slate-200 bg-white p-5">
              <p className="text-xs text-slate-500">Effective fee rate</p>
              <p className="mt-2 text-2xl font-semibold tabular-nums text-slate-900">
                {computed.effectiveTakeRate.toFixed(1)}%
              </p>
            </div>
          </div>

          <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
            <table className="w-full min-w-[720px] text-left text-sm">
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
                {payouts.map((payout) => {
                  const netAmount = Number.isFinite(payout.netUsd)
                    ? payout.netUsd
                    : Math.max(0, payout.grossUsd - payout.platformFeeUsd);
                  return (
                    <tr key={payout.id}>
                      <td className="px-4 py-3 font-mono text-xs text-slate-900">
                        {payout.id}
                      </td>
                      <td className="px-4 py-3 text-slate-700">
                        {payout.period}
                      </td>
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
                        ${netAmount.toFixed(2)}
                      </td>
                      <td className="px-4 py-3">
                        <StatusBadge status={payout.status} />
                      </td>
                    </tr>
                  );
                })}
                {!payouts.length && (
                  <tr>
                    <td
                      colSpan={7}
                      className="px-4 py-8 text-center text-slate-500"
                    >
                      No settlement payouts recorded yet.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}