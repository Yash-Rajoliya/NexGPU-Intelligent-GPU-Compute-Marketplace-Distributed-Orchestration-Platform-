import type { MarketPoint } from "../../types/operations";

export function MarketChart({ points }: { points: MarketPoint[] }) {
  const latestByPool = Object.values(
    points.reduce<Record<string, MarketPoint>>((acc, pt) => {
      const key = `${pt.region}::${pt.gpuModel}`;
      const existing = acc[key];
      if (!existing || pt.timestamp >= existing.timestamp) {
        acc[key] = pt;
      }
      return acc;
    }, {}),
  );

  const maxPrice = Math.max(
    1,
    ...latestByPool.map((p) =>
      Number.isFinite(p.clearingPriceUsd) ? Math.max(0, p.clearingPriceUsd) : 0,
    ),
  );

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="mb-4 flex items-center justify-between gap-2">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Spot market clearing prices
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Hourly clearing rates, active offers, open bids, and pool utilization.
          </p>
        </div>
        <span className="text-xs text-slate-500">USD / GPU-hr</span>
      </div>

      {!latestByPool.length ? (
        <div className="rounded-lg border border-dashed border-slate-200 py-8 text-center text-sm text-slate-500">
          No marketplace pricing telemetry available.
        </div>
      ) : (
        <div className="space-y-3">
          {latestByPool.slice(0, 8).map((pt) => {
            const price = Number.isFinite(pt.clearingPriceUsd)
              ? Math.max(0, pt.clearingPriceUsd)
              : 0;
            const widthPct = Math.max(
              6,
              Math.min(100, Math.round((price / maxPrice) * 100)),
            );
            return (
              <div key={`${pt.region}-${pt.gpuModel}`} className="space-y-1">
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                  <span className="font-medium text-slate-800">
                    {pt.gpuModel}{" "}
                    <span className="text-slate-500">({pt.region})</span>
                  </span>
                  <span className="font-semibold tabular-nums text-slate-900">
                    ${price.toFixed(2)}/hr{" "}
                    <span className="font-normal text-slate-500">
                      • {pt.activeListings} offers / {pt.openBids} bids (
                      {Math.round(pt.utilizationPct)}% util)
                    </span>
                  </span>
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full rounded-full bg-emerald-600 transition-all"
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