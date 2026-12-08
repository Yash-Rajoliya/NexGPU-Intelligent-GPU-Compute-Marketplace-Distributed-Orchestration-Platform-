import type { GpuRow } from "./GpuInventory";

export function CapacityOverview({ gpus }: { gpus: GpuRow[] }) {
  const total = gpus.length;
  const healthy = gpus.filter((gpu) => gpu.health.toUpperCase() === "HEALTHY").length;
  const allocated = gpus.filter((gpu) => gpu.allocated).length;
  const free = Math.max(0, total - allocated);

  const cards = [
    ["Registered GPUs", total],
    ["Healthy GPUs", healthy],
    ["Allocated GPUs", allocated],
    ["Unallocated GPUs", free],
  ] as const;

  return (
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      {cards.map(([label, value]) => (
        <article key={label} className="rounded-xl border bg-white p-5">
          <p className="text-sm text-slate-500">{label}</p>
          <p className="mt-3 text-2xl font-semibold tabular-nums">{value.toLocaleString()}</p>
        </article>
      ))}
    </div>
  );
}