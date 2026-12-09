import { StatusBadge } from "../common/StatusBadge";
import type { ProviderGpuDevice } from "../../types/node";

export type { ProviderGpuDevice };

export function GpuInventory({
  gpus,
  onResetEcc,
}: {
  gpus: ProviderGpuDevice[];
  onResetEcc?: (gpuId: string) => void;
}) {
  const healthyCount = gpus.filter((g) => g.health === "HEALTHY").length;
  const allocatedCount = gpus.filter(
    (g) => Boolean(g.allocated) || Boolean(g.allocatedWorkloadId),
  ).length;
  const totalMemoryGiB = gpus.reduce(
    (sum, g) => sum + Math.max(0, g.memoryMiB) / 1024,
    0,
  );

  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-200 p-5">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            GPU inventory
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Per-accelerator NVML telemetry, VRAM allocation, thermal load, and ECC status.
          </p>
        </div>

        <div className="flex flex-wrap gap-3 text-xs">
          <div className="rounded-lg bg-slate-50 px-3 py-1.5">
            <span className="text-slate-500">Healthy: </span>
            <span className="font-semibold tabular-nums text-slate-900">
              {healthyCount}/{gpus.length}
            </span>
          </div>
          <div className="rounded-lg bg-slate-50 px-3 py-1.5">
            <span className="text-slate-500">Allocated: </span>
            <span className="font-semibold tabular-nums text-slate-900">
              {allocatedCount}/{gpus.length}
            </span>
          </div>
          <div className="rounded-lg bg-slate-50 px-3 py-1.5">
            <span className="text-slate-500">Total VRAM: </span>
            <span className="font-semibold tabular-nums text-slate-900">
              {totalMemoryGiB.toFixed(0)} GiB
            </span>
          </div>
        </div>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full min-w-[780px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {[
                "Device",
                "Model",
                "Node / Cluster",
                "VRAM",
                "Compute / Temp",
                "ECC",
                "Health",
                "Allocation",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {gpus.map((gpu) => {
              const isAllocated =
                Boolean(gpu.allocated) || Boolean(gpu.allocatedWorkloadId);
              const safeTemp = Number.isFinite(gpu.temperatureC)
                ? gpu.temperatureC
                : 0;
              const safeUtil = Number.isFinite(gpu.utilizationPct)
                ? Math.max(0, Math.min(100, gpu.utilizationPct))
                : 0;
              const safeEcc = Number.isFinite(gpu.eccErrors)
                ? Math.max(0, gpu.eccErrors)
                : 0;

              return (
                <tr key={gpu.id}>
                  <td className="px-4 py-3">
                    <p className="font-mono text-xs font-semibold text-slate-900">
                      GPU-{gpu.index}
                    </p>
                    <p className="mt-0.5 font-mono text-xs text-slate-500">
                      {gpu.id}
                    </p>
                  </td>
                  <td className="px-4 py-3 font-medium text-slate-800">
                    {gpu.model}
                  </td>
                  <td className="px-4 py-3 text-xs text-slate-700">
                    <p className="font-mono">{gpu.nodeId}</p>
                    <p className="mt-0.5 text-slate-500">{gpu.clusterId}</p>
                  </td>
                  <td className="px-4 py-3 tabular-nums text-slate-700">
                    {(Math.max(0, gpu.memoryMiB) / 1024).toFixed(0)} GiB
                  </td>
                  <td className="px-4 py-3 tabular-nums text-slate-700">
                    <p>{safeUtil}% util</p>
                    <p
                      className={`text-xs ${
                        safeTemp >= 85
                          ? "font-medium text-red-600"
                          : safeTemp >= 75
                            ? "text-amber-700"
                            : "text-slate-500"
                      }`}
                    >
                      {safeTemp.toFixed(1)} °C
                    </p>
                  </td>
                  <td className="px-4 py-3 tabular-nums">
                    <div className="flex items-center gap-2">
                      <span
                        className={
                          safeEcc > 0
                            ? "font-semibold text-red-600"
                            : "text-slate-600"
                        }
                      >
                        {safeEcc}
                      </span>
                      {safeEcc > 0 && onResetEcc && (
                        <button
                          type="button"
                          onClick={() => onResetEcc(gpu.id)}
                          className="rounded border border-slate-300 px-2 py-0.5 text-xs text-slate-700 hover:bg-slate-100"
                        >
                          Clear
                        </button>
                      )}
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <StatusBadge status={gpu.health} />
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-600">
                    {gpu.allocatedWorkloadId ??
                      (isAllocated ? "Allocated" : "Available")}
                  </td>
                </tr>
              );
            })}
            {!gpus.length && (
              <tr>
                <td
                  colSpan={8}
                  className="px-4 py-8 text-center text-slate-500"
                >
                  No GPUs detected in inventory.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}