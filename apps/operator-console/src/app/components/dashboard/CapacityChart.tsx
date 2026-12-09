import type { CapacityAllocationPoint } from "../../services/capacity";

export function CapacityChart({
  points,
}: {
  points: CapacityAllocationPoint[];
}) {
  const latestByRegion = Object.values(
    points.reduce<Record<string, CapacityAllocationPoint>>((acc, pt) => {
      acc[pt.region] = pt;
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
            Allocated, free, and faulted GPU distribution across active regions.
          </p>
        </div>
        <span className="text-xs text-slate-500">
          {points.length} telemetry samples
        </span>
      </div>

      {!latestByRegion.length ? (
        <div className="rounded-lg border border-dashed border-slate-200 py-8 text-center text-sm text-slate-500">
          No capacity telemetry series available.
        </div>
      ) : (
        <div className="space-y-4">
          {latestByRegion.map((item) => {
            const total = Math.max(1, item.totalGpus);
            const allocatedPct = Math.min(
              100,
              Math.max(0, (item.allocatedGpus / total) * 100),
            );
            const unhealthyPct = Math.min(
              100 - allocatedPct,
              Math.max(0, (item.unhealthyGpus / total) * 100),
            );

            return (
              <div key={item.region} className="space-y-1.5">
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                  <span className="font-semibold text-slate-900">
                    {item.region}{" "}
                    <span className="font-mono font-normal text-slate-500">
                      ({item.gpuModel})
                    </span>
                  </span>
                  <span className="tabular-nums text-slate-600">
                    {item.allocatedGpus} allocated • {item.availableGpus} free •{" "}
                    {item.unhealthyGpus} faulted / {item.totalGpus} total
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