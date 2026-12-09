import { StatusBadge } from "../common/StatusBadge";
import type { ProviderNode } from "../../types/node";

export type ProviderNodeSummary = ProviderNode;

export function NodeTable({
  nodes,
  selectedNodeId,
  onSelectNode,
  onToggleDrain,
}: {
  nodes: ProviderNode[];
  selectedNodeId?: string | null;
  onSelectNode?: (node: ProviderNode) => void;
  onToggleDrain?: (node: ProviderNode) => void;
}) {
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
      <table className="w-full min-w-[780px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            {[
              "Node",
              "Cluster / Region",
              "GPU Model",
              "Allocation",
              "Uptime",
              "Status",
              "Actions",
            ].map((header) => (
              <th key={header} className="px-4 py-3 font-medium">
                {header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-200">
          {nodes.map((node) => {
            const safeTotal = Math.max(0, node.totalGpus);
            const safeAllocated = Math.max(
              0,
              Math.min(safeTotal, node.allocatedGpus),
            );
            const isSelected = selectedNodeId === node.id;

            return (
              <tr
                key={node.id}
                onClick={onSelectNode ? () => onSelectNode(node) : undefined}
                className={`transition ${
                  isSelected ? "bg-blue-50/40" : ""
                } ${onSelectNode ? "cursor-pointer hover:bg-slate-50" : ""}`}
              >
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
                  {safeAllocated} / {safeTotal} GPUs
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-600">
                  {node.uptime}
                </td>
                <td className="px-4 py-3">
                  <StatusBadge status={node.status} />
                </td>
                <td
                  className="px-4 py-3"
                  onClick={(e) => e.stopPropagation()}
                >
                  <div className="flex items-center gap-2">
                    {onSelectNode && (
                      <button
                        type="button"
                        onClick={() => onSelectNode(node)}
                        className="rounded-lg border border-slate-200 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                      >
                        Inspect
                      </button>
                    )}
                    {onToggleDrain && (
                      <button
                        type="button"
                        onClick={() => onToggleDrain(node)}
                        className="rounded-lg border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                      >
                        {node.status === "DRAINING" ? "Uncordon" : "Drain"}
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            );
          })}
          {!nodes.length && (
            <tr>
              <td
                colSpan={7}
                className="px-4 py-8 text-center text-slate-500"
              >
                No GPU nodes available.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}