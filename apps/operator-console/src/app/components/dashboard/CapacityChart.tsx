import type { CapacityAllocationPoint } from "../../services/capacity";

export function CapacityChart({
  points,
}: {
  points: CapacityAllocationPoint[];
}) {
  const latestByPool = Object.values(
    points.reduce<Record<string, CapacityAllocationPoint>>((acc, pt) => {
      const key = `${pt.region}::${pt.gpuModel}`;
      const existing = acc[key];
      if (!existing || pt.timestamp >= existing.timestamp) {
        acc[key] = pt;
      }
      return acc;
    }, {}),
  );

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="mb-4 flex items-center justify-between gap-2">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Regional GPU allocation
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Allocated, free, and faulted GPU distribution across regions and models.
          </p>
        </div>
        <span className="text-xs tabular-nums text-slate-500">
          {points.length} telemetry samples
        </span>
      </div>

      {!latestByPool.length ? (
        <div className="rounded-lg border border-dashed border-slate-200 py-8 text-center text-sm text-slate-500">
          No capacity telemetry series available.
        </div>
      ) : (
        <div className="space-y-4">
          {latestByPool.map((item) => {
            const total = Math.max(0, item.totalGpus);
            const allocated = Math.max(0, Math.min(total, item.allocatedGpus));
            const unhealthy = Math.max(
              0,
              Math.min(Math.max(0, total - allocated), item.unhealthyGpus),
            );
            const available =
              typeof item.availableGpus === "number"
                ? Math.max(0, item.availableGpus)
                : Math.max(0, total - allocated - unhealthy);

            const denom = Math.max(1, total);
            const allocatedPct = Math.min(100, (allocated / denom) * 100);
            const unhealthyPct = Math.min(
              Math.max(0, 100 - allocatedPct),
              (unhealthy / denom) * 100,
            );

            return (
              <div
                key={`${item.region}-${item.gpuModel}`}
                className="space-y-1.5"
              >
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                  <span className="font-semibold text-slate-900">
                    {item.region}{" "}
                    <span className="font-mono font-normal text-slate-500">
                      ({item.gpuModel})
                    </span>
                  </span>
                  <span className="tabular-nums text-slate-600">
                    {allocated} allocated • {available} free • {unhealthy} faulted /{" "}
                    {total} total
                  </span>
                </div>
                <div className="flex h-3 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full bg-blue-600 transition-all"
                    style={{ width: `${allocatedPct}%` }}
                  />
                  <div
                    className="h-full bg-red-500 transition-all"
                    style={{ width: `${unhealthyPct}%` }}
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