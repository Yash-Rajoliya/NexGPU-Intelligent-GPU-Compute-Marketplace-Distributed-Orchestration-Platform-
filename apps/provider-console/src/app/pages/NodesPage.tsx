import { useMemo, useState } from "react";
import { useNodes } from "../hooks/useNodes";
import { useGpus } from "../hooks/useGpus";
import { NodeTable } from "../components/nodes/NodeTable";
import { NodeDetails } from "../components/nodes/NodeDetails";
import { Input } from "../components/common/Input";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";
import type { ProviderNode } from "../types/node";

export function NodesPage() {
  const { nodes, loading, error, refresh, drain, uncordon } = useNodes();
  const { gpus, refresh: refreshGpus, resetEcc } = useGpus();
  const [selectedNodeId, setSelectedNodeId] = useState<string | null>(null);
  const [query, setQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState<string>("ALL");

  const filteredNodes = useMemo(() => {
    return nodes.filter((node) => {
      const matchesStatus =
        statusFilter === "ALL" || node.status === statusFilter;
      const q = query.trim().toLowerCase();
      const matchesQuery =
        !q ||
        node.id.toLowerCase().includes(q) ||
        node.hostname.toLowerCase().includes(q) ||
        node.gpuModel.toLowerCase().includes(q) ||
        node.clusterId.toLowerCase().includes(q);
      return matchesStatus && matchesQuery;
    });
  }, [nodes, query, statusFilter]);

  const selectedNode = useMemo(() => {
    if (!selectedNodeId) return null;
    const node = nodes.find((n) => n.id === selectedNodeId);
    if (!node) return null;
    const nodeGpus = gpus.filter((g) => g.nodeId === node.id);
    return {
      ...node,
      gpus: nodeGpus,
    };
  }, [selectedNodeId, nodes, gpus]);

  const handleToggleDrain = async (node: ProviderNode) => {
    if (node.status === "DRAINING") {
      await uncordon(node.id);
    } else {
      await drain(node.id, { graceful: true, reason: "Operator drain" });
    }
  };

  const handleRefreshAll = () => {
    void refresh();
    void refreshGpus();
  };

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            GPU nodes
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Inspect accelerator allocation, node drain state, and per-node GPU telemetry.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <Input
            placeholder="Filter by node, cluster, or GPU…"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            containerClassName="w-60"
          />
          <select
            aria-label="Filter nodes by status"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All statuses</option>
            <option value="ONLINE">Online</option>
            <option value="DRAINING">Draining</option>
            <option value="CORDONED">Cordoned</option>
            <option value="DEGRADED">Degraded</option>
            <option value="OFFLINE">Offline</option>
          </select>
          <button
            type="button"
            onClick={handleRefreshAll}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh
          </button>
        </div>
      </div>

      {error && <ErrorState message={error} onRetry={handleRefreshAll} />}

      {loading ? (
        <Loading label="Loading GPU nodes…" rows={4} />
      ) : (
        <NodeTable
          nodes={filteredNodes}
          selectedNodeId={selectedNodeId}
          onSelectNode={(node) => setSelectedNodeId(node.id)}
          onToggleDrain={(node) => void handleToggleDrain(node)}
        />
      )}

      {selectedNode && (
        <NodeDetails
          node={selectedNode}
          onClose={() => setSelectedNodeId(null)}
          onToggleDrain={(node) => void handleToggleDrain(node)}
          onResetGpuEcc={(gpuId) => void resetEcc(gpuId)}
        />
      )}
    </div>
  );
}