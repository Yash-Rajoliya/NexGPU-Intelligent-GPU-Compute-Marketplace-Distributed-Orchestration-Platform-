import { useEffect, useState } from "react";
import { apiRequest } from "../services/api";
import type { ProviderWorkload } from "../types/workload";
import { WorkloadTable } from "../components/workloads/WorkloadTable";
import { LoadingState } from "../components/common/LoadingState";
import { ErrorState } from "../components/common/ErrorState";

export function WorkloadsPage() {
  const [workloads, setWorkloads] = useState<ProviderWorkload[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();

    apiRequest<ProviderWorkload[]>("/v1/providers/me/workloads", {
      signal: controller.signal,
    })
      .then(setWorkloads)
      .catch((err: unknown) => {
        if (!controller.signal.aborted) {
          setError(err instanceof Error ? err.message : "Unable to load workloads.");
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
        <h1 className="page-title">Workloads</h1>
        <p className="page-description">Monitor workloads scheduled on your infrastructure.</p>
      </header>
      {error && <ErrorState message={error} />}
      {loading ? <LoadingState label="Loading workloads…" /> : <WorkloadTable workloads={workloads} />}
    </div>
  );
}