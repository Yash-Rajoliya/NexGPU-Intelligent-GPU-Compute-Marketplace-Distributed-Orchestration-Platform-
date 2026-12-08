import { StatusBadge } from "../common/StatusBadge";

export interface ProviderGpuDevice {
  id: string;
  index: number;
  model: string;
  memoryMiB: number;
  utilizationPct: number;
  temperatureC: number;
  eccErrors: number;
  health: "HEALTHY" | "DEGRADED" | "UNHEALTHY";
  allocatedWorkloadId?: string | null;
}

export function GpuInventory({
  gpus,
  onResetEcc,
}: {
  gpus: ProviderGpuDevice[];
  onResetEcc?: (gpuId: string) => void;
}) {
  const healthyCount = gpus.filter((g) => g.health === "HEALTHY").length;
  const allocatedCount = gpus.filter((g) => Boolean(g.allocatedWorkloadId)).length;
  const totalMemoryGiB = gpus.reduce(
    (sum, g) => sum + Math.max(0, g.memoryMiB) / 1024,
    0,
  );

  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-200 p-5">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Node GPU inventory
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
                "VRAM",
                "Compute / Temp",
                "ECC",
                "Health",
                "Workload",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {gpus.map((gpu) => (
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
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  {(gpu.memoryMiB / 1024).toFixed(0)} GiB
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  <p>{gpu.utilizationPct}% util</p>
                  <p
                    className={`text-xs ${
                      gpu.temperatureC >= 85
                        ? "font-medium text-red-600"
                        : gpu.temperatureC >= 75
                          ? "text-amber-700"
                          : "text-slate-500"
                    }`}
                  >
                    {gpu.temperatureC.toFixed(1)} °C
                  </p>
                </td>
                <td className="px-4 py-3 tabular-nums">
                  <div className="flex items-center gap-2">
                    <span
                      className={
                        gpu.eccErrors > 0
                          ? "font-semibold text-red-600"
                          : "text-slate-600"
                      }
                    >
                      {gpu.eccErrors}
                    </span>
                    {gpu.eccErrors > 0 && onResetEcc && (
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
                  {gpu.allocatedWorkloadId ?? "Idle"}
                </td>
              </tr>
            ))}
            {!gpus.length && (
              <tr>
                <td
                  colSpan={7}
                  className="px-4 py-8 text-center text-slate-500"
                >
                  No GPUs detected on this node.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}