import { useMemo, useState } from "react";
import { useGpus } from "../hooks/useGpus";
import { GpuInventory } from "../components/nodes/GpuInventory";
import { Input } from "../components/common/Input";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function GpusPage() {
  const { gpus, loading, error, refresh, resetEcc } = useGpus();
  const [modelFilter, setModelFilter] = useState("ALL");
  const [healthFilter, setHealthFilter] = useState("ALL");
  const [search, setSearch] = useState("");

  const models = useMemo(() => {
    return Array.from(new Set(gpus.map((g) => g.model))).sort();
  }, [gpus]);

  const filteredGpus = useMemo(() => {
    return gpus.filter((gpu) => {
      const matchesModel = modelFilter === "ALL" || gpu.model === modelFilter;
      const matchesHealth =
        healthFilter === "ALL" || gpu.health === healthFilter;
      const q = search.trim().toLowerCase();
      const matchesQuery =
        !q ||
        gpu.id.toLowerCase().includes(q) ||
        gpu.nodeId.toLowerCase().includes(q) ||
        gpu.clusterId.toLowerCase().includes(q) ||
        (gpu.allocatedWorkloadId ?? "").toLowerCase().includes(q);
      return matchesModel && matchesHealth && matchesQuery;
    });
  }, [gpus, modelFilter, healthFilter, search]);

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            GPU accelerator inventory
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Monitor all GPUs across provider nodes, including VRAM, temperature, ECC counters, and workload bindings.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <Input
            placeholder="Search GPU, node, or workload…"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            containerClassName="w-56"
          />
          <select
            aria-label="Filter by GPU model"
            value={modelFilter}
            onChange={(e) => setModelFilter(e.target.value)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All models</option>
            {models.map((model) => (
              <option key={model} value={model}>
                {model}
              </option>
            ))}
          </select>
          <select
            aria-label="Filter by GPU health"
            value={healthFilter}
            onChange={(e) => setHealthFilter(e.target.value)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All health</option>
            <option value="HEALTHY">Healthy</option>
            <option value="DEGRADED">Degraded</option>
            <option value="UNHEALTHY">Unhealthy</option>
          </select>
          <button
            type="button"
            onClick={() => void refresh()}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh
          </button>
        </div>
      </div>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}

      {loading ? (
        <Loading label="Loading GPU inventory…" rows={4} />
      ) : (
        <GpuInventory
          gpus={filteredGpus}
          onResetEcc={(gpuId) => void resetEcc(gpuId)}
        />
      )}
    </div>
  );
}