import { useEffect, useState } from "react";
import { CapacityOverview } from "../components/capacity/CapacityOverview";
import { GpuInventory, type GpuRow } from "../components/capacity/GpuInventory";
import { useApi } from "../providers";

export function CapacityPage() {
  const api = useApi();
  const [gpus, setGpus] = useState<GpuRow[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: GpuRow[] }>("/v1/capacity/gpus")
      .then((result) => active && setGpus(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load GPU inventory"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">GPU Capacity</h1>
        <p className="mt-1 text-sm text-slate-500">Inspect allocatable GPUs and current health.</p>
      </header>
      <CapacityOverview gpus={gpus} />
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <GpuInventory items={gpus} />
    </section>
  );
}