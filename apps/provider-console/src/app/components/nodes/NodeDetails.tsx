import { StatusBadge } from "../common/StatusBadge";
import { GpuInventory, type ProviderGpuDevice } from "./GpuInventory";

export interface ProviderNodeDetail {
  id: string;
  hostname: string;
  clusterId: string;
  region: string;
  status: "ONLINE" | "DRAINING" | "OFFLINE";
  ipAddress: string;
  kernelVersion: string;
  driverVersion: string;
  agentVersion: string;
  cpuUtilizationPct: number;
  memoryUtilizationPct: number;
  lastHeartbeatAt: string;
  gpus: ProviderGpuDevice[];
}

export function NodeDetails({
  node,
  onClose,
  onToggleDrain,
  onResetGpuEcc,
}: {
  node: ProviderNodeDetail;
  onClose?: () => void;
  onToggleDrain?: (nodeId: string) => void;
  onResetGpuEcc?: (gpuId: string) => void;
}) {
  return (
    <div className="space-y-6">
      <section className="rounded-xl border border-slate-200 bg-white p-5">
        <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-100 pb-4">
          <div>
            <div className="flex flex-wrap items-center gap-2.5">
              <h2 className="text-lg font-semibold text-slate-900">
                {node.hostname}
              </h2>
              <StatusBadge status={node.status} />
            </div>
            <p className="mt-1 font-mono text-xs text-slate-500">
              Node ID: {node.id} • Cluster: {node.clusterId} • Region: {node.region}
            </p>
          </div>

          <div className="flex items-center gap-2">
            {onToggleDrain && (
              <button
                type="button"
                onClick={() => onToggleDrain(node.id)}
                className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
              >
                {node.status === "DRAINING" ? "Uncordon node" : "Drain node"}
              </button>
            )}
            {onClose && (
              <button
                type="button"
                onClick={onClose}
                className="rounded-lg bg-slate-900 px-3 py-1.5 text-xs font-medium text-white hover:bg-slate-800"
              >
                Close
              </button>
            )}
          </div>
        </div>

        <dl className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-4 text-sm">
          <div>
            <dt className="text-xs text-slate-500">Management IP</dt>
            <dd className="mt-0.5 font-mono text-xs font-medium text-slate-900">
              {node.ipAddress}
            </dd>
          </div>
          <div>
            <dt className="text-xs text-slate-500">NVIDIA Driver / Kernel</dt>
            <dd className="mt-0.5 font-mono text-xs text-slate-700">
              {node.driverVersion} • {node.kernelVersion}
            </dd>
          </div>
          <div>
            <dt className="text-xs text-slate-500">Provider Agent</dt>
            <dd className="mt-0.5 font-mono text-xs text-slate-700">
              {node.agentVersion}
            </dd>
          </div>
          <div>
            <dt className="text-xs text-slate-500">Last Heartbeat</dt>
            <dd className="mt-0.5 font-mono text-xs text-slate-700">
              {node.lastHeartbeatAt}
            </dd>
          </div>
          <div>
            <dt className="text-xs text-slate-500">Host CPU Utilization</dt>
            <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
              {node.cpuUtilizationPct.toFixed(1)}%
            </dd>
          </div>
          <div>
            <dt className="text-xs text-slate-500">Host RAM Utilization</dt>
            <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
              {node.memoryUtilizationPct.toFixed(1)}%
            </dd>
          </div>
          <div>
            <dt className="text-xs text-slate-500">Attached GPUs</dt>
            <dd className="mt-0.5 font-semibold tabular-nums text-slate-900">
              {node.gpus.length}
            </dd>
          </div>
        </dl>
      </section>

      <GpuInventory gpus={node.gpus} onResetEcc={onResetGpuEcc} />
    </div>
  );
}