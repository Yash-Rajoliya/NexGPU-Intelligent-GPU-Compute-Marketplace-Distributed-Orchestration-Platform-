import { useCallback, useEffect, useRef, useState } from "react";
import * as clustersService from "../services/clusters";
import type {
  CreateClusterRequest,
  ProviderCluster,
} from "../services/clusters";
import { providerStore } from "../store/providerStore";
import { ClusterForm } from "../components/clusters/ClusterForm";
import { ClusterTable } from "../components/clusters/ClusterTable";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function ClustersPage() {
  const [clusters, setClusters] = useState<ProviderCluster[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [showCreateForm, setShowCreateForm] = useState<boolean>(false);
  const seqRef = useRef(0);
  const abortRef = useRef<AbortController | null>(null);

  const loadClusters = useCallback(async () => {
    abortRef.current?.abort();
    const controller = new AbortController();
    abortRef.current = controller;
    const seq = ++seqRef.current;

    setLoading(true);
    setError(null);

    try {
      const token = providerStore.getState().session?.accessToken;
      const items = await clustersService.listClusters(
        undefined,
        token,
        controller.signal,
      );
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setClusters(items);
      providerStore.markSynced();
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error ? err.message : "Unable to load provider clusters.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
  }, []);

  useEffect(() => {
    void loadClusters();
    return () => {
      abortRef.current?.abort();
    };
  }, [loadClusters]);

  const handleCreateCluster = async (payload: CreateClusterRequest) => {
    const token = providerStore.getState().session?.accessToken;
    const created = await clustersService.createCluster(payload, token);
    setClusters((prev) => [created, ...prev.filter((c) => c.id !== created.id)]);
    setShowCreateForm(false);
  };

  const handleSyncHeartbeat = async (clusterId: string) => {
    setError(null);
    try {
      const token = providerStore.getState().session?.accessToken;
      const updated = await clustersService.syncClusterHeartbeat(
        clusterId,
        token,
      );
      setClusters((prev) =>
        prev.map((c) => (c.id === clusterId ? updated : c)),
      );
      providerStore.markSynced();
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Unable to synchronize cluster heartbeat.",
      );
    }
  };

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Provider clusters
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Manage GPU clusters, node health counts, and control-plane heartbeat sync.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => void loadClusters()}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh
          </button>
          <button
            type="button"
            onClick={() => setShowCreateForm((v) => !v)}
            className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800"
          >
            {showCreateForm ? "Close form" : "Register cluster"}
          </button>
        </div>
      </div>

      {error && (
        <ErrorState
          message={error}
          onRetry={() => void loadClusters()}
        />
      )}

      {showCreateForm && (
        <ClusterForm
          onSubmit={handleCreateCluster}
          onCancel={() => setShowCreateForm(false)}
        />
      )}

      {loading ? (
        <Loading label="Loading provider clusters…" rows={4} />
      ) : (
        <ClusterTable
          clusters={clusters}
          onSyncHeartbeat={(id) => void handleSyncHeartbeat(id)}
        />
      )}
    </div>
  );
}