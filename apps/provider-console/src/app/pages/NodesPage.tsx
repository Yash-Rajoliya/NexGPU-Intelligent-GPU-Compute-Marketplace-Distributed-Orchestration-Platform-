import { useMemo, useState } from "react";
import { StatusBadge } from "../components/common/StatusBadge";
import { Input } from "../components/common/Input";

interface ProviderNode {
  id: string;
  hostname: string;
  clusterId: string;
  region: string;
  gpuModel: string;
  totalGpus: number;
  allocatedGpus: number;
  status: "ONLINE" | "DRAINING" | "OFFLINE";
  uptime: string;
}

const INITIAL_NODES: ProviderNode[] = [
  {
    id: "node-gpu-01",
    hostname: "gpu-worker-ap-south-1a-01.internal",
    clusterId: "cluster-mumbai-01",
    region: "ap-south-1",
    gpuModel: "H100-80GB",
    totalGpus: 8,
    allocatedGpus: 6,
    status: "ONLINE",
    uptime: "19d 14h",
  },
  {
    id: "node-gpu-02",
    hostname: "gpu-worker-ap-south-1a-02.internal",
    clusterId: "cluster-mumbai-01",
    region: "ap-south-1",
    gpuModel: "A100-80GB",
    totalGpus: 8,
    allocatedGpus: 8,
    status: "ONLINE",
    uptime: "42d 08h",
  },
  {
    id: "node-gpu-03",
    hostname: "gpu-worker-ap-south-1b-01.internal",
    clusterId: "cluster-mumbai-02",
    region: "ap-south-1",
    gpuModel: "L40S-48GB",
    totalGpus: 4,
    allocatedGpus: 0,
    status: "DRAINING",
    uptime: "6d 03h",
  },
];

export function NodesPage() {
  const [nodes, setNodes] = useState<ProviderNode[]>(INITIAL_NODES);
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
        node.gpuModel.toLowerCase().includes(q);
      return matchesStatus && matchesQuery;
    });
  }, [nodes, query, statusFilter]);

  const toggleDrain = (nodeId: string) => {
    setNodes((prev) =>
      prev.map((n) => {
        if (n.id !== nodeId) return n;
        const nextStatus = n.status === "DRAINING" ? "ONLINE" : "DRAINING";
        return { ...n, status: nextStatus };
      }),
    );
  };

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            GPU nodes
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Inspect accelerator allocation, node drain state, and active host uptime.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <Input
            placeholder="Filter by node or GPU model…"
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
            <option value="OFFLINE">Offline</option>
          </select>
        </div>
      </div>

      <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
        <table className="w-full min-w-[780px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {[
                "Node",
                "Cluster / Region",
                "GPU Model",
                "GPU Allocation",
                "Uptime",
                "Status",
                "Action",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {filteredNodes.map((node) => (
              <tr key={node.id}>
                <td className="px-4 py-3">
                  <p className="font-mono text-xs font-semibold text-slate-900">
                    {node.id}
                  </p>
                  <p className="mt-0.5 font-mono text-xs text-slate-500">
                    {node.hostname}
                  </p>
                </td>
                <td className="px-4 py-3 text-slate-700">
                  <p>{node.clusterId}</p>
                  <p className="text-xs text-slate-500">{node.region}</p>
                </td>
                <td className="px-4 py-3 font-medium text-slate-800">
                  {node.gpuModel}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  {node.allocatedGpus} / {node.totalGpus} GPUs
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-600">
                  {node.uptime}
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={node.status} />
                </td>
                <td className="px-4 py-3">
                  <button
                    type="button"
                    onClick={() => toggleDrain(node.id)}
                    className="rounded-lg border border-slate-300 px-3 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                  >
                    {node.status === "DRAINING" ? "Uncordon" : "Drain"}
                  </button>
                </td>
              </tr>
            ))}
            {!filteredNodes.length && (
              <tr>
                <td
                  colSpan={7}
                  className="px-4 py-8 text-center text-slate-500"
                >
                  No GPU nodes match the current filter.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}