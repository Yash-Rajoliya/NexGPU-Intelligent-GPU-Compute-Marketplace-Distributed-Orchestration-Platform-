import { useCallback, useEffect, useState } from "react";
import { apiRequest } from "../services/api";
import type { Cluster } from "../types/capacity";
import { ClusterTable } from "../components/clusters/ClusterTable";
import { ClusterForm } from "../components/clusters/ClusterForm";
import { Button } from "../components/common/Button";
import { Modal } from "../components/common/Modal";
import { LoadingState } from "../components/common/LoadingState";
import { ErrorState } from "../components/common/ErrorState";

export function ClustersPage() {
  const [clusters, setClusters] = useState<Cluster[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [formOpen, setFormOpen] = useState(false);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setClusters(await apiRequest<Cluster[]>("/v1/providers/me/clusters"));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load clusters.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  async function createCluster(input: { name: string; region: string }) {
    const cluster = await apiRequest<Cluster>("/v1/providers/me/clusters", {
      method: "POST",
      body: input,
    });
    setClusters((current) => [cluster, ...current]);
    setFormOpen(false);
  }

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h1 className="page-title">Clusters</h1>
          <p className="page-description">Register and manage your GPU clusters.</p>
        </div>
        <Button onClick={() => setFormOpen(true)}>Register cluster</Button>
      </header>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}
      {loading ? <LoadingState label="Loading clusters…" /> : (
        <ClusterTable clusters={clusters} />
      )}

      <Modal open={formOpen} title="Register a cluster" onClose={() => setFormOpen(false)}>
        <ClusterForm onSubmit={createCluster} onCancel={() => setFormOpen(false)} />
      </Modal>
    </div>
  );
}