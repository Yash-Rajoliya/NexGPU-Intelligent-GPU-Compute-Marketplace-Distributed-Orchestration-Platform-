import type { MarketPoint } from "../../types/operations";

export function MarketChart({ points }: { points: MarketPoint[] }) {
  const maxPrice = Math.max(
    1,
    ...points.map((p) => (Number.isFinite(p.clearingPriceUsd) ? p.clearingPriceUsd : 0)),
  );

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="mb-4 flex items-center justify-between gap-2">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Spot market clearing prices
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Hourly clearing rates, active offers, and open marketplace bids.
          </p>
        </div>
        <span className="text-xs text-slate-500">USD / GPU-hr</span>
      </div>

      {!points.length ? (
        <div className="rounded-lg border border-dashed border-slate-200 py-8 text-center text-sm text-slate-500">
          No marketplace pricing telemetry available.
        </div>
      ) : (
        <div className="space-y-3">
          {points.slice(0, 8).map((pt, idx) => {
            const widthPct = Math.max(
              6,
              Math.min(100, Math.round((pt.clearingPriceUsd / maxPrice) * 100)),
            );
            return (
              <div key={`${pt.region}-${pt.gpuModel}-${idx}`} className="space-y-1">
                <div className="flex items-center justify-between text-xs">
                  <span className="font-medium text-slate-800">
                    {pt.gpuModel}{" "}
                    <span className="text-slate-500">({pt.region})</span>
                  </span>
                  <span className="font-semibold tabular-nums text-slate-900">
                    ${pt.clearingPriceUsd.toFixed(2)}/hr{" "}
                    <span className="font-normal text-slate-500">
                      • {pt.activeListings} offers / {pt.openBids} bids
                    </span>
                  </span>
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full rounded-full bg-emerald-600"
                    style={{ width: `${widthPct}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}