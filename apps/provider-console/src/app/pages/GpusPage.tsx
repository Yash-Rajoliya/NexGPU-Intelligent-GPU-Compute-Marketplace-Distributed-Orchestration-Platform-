import { useEffect, useState } from "react";
import { apiRequest } from "../services/api";
import type { Gpu } from "../types/capacity";
import { GpuTable } from "../components/gpus/GpuTable";
import { LoadingState } from "../components/common/LoadingState";
import { ErrorState } from "../components/common/ErrorState";

export function GpusPage() {
  const [gpus, setGpus] = useState<Gpu[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();

    apiRequest<Gpu[]>("/v1/providers/me/gpus", { signal: controller.signal })
      .then(setGpus)
      .catch((err: unknown) => {
        if (!controller.signal.aborted) {
          setError(err instanceof Error ? err.message : "Unable to load GPU inventory.");
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });

    return () => controller.abort();
  }, []);

  return (
    <div className="space-y-6">
      <header>
        <h1 className="page-title">GPU inventory</h1>
        <p className="page-description">Inspect GPU models, memory, allocation, and health.</p>
      </header>
      {error && <ErrorState message={error} />}
      {loading ? <LoadingState label="Loading GPUs…" /> : <GpuTable gpus={gpus} />}
    </div>
  );
}