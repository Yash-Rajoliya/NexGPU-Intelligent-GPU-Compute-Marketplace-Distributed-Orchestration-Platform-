import { Table, type TableColumn } from "../common/Table";
import { StatusBadge } from "../common/StatusBadge";
import type { OperatorRecord } from "../../providers";

interface GpuRecord extends OperatorRecord {
  clusterId?: string;
  model?: string;
  memoryMiB?: number;
  health?: string;
  allocated?: boolean;
  utilizationPercent?: number;
}

export function GpuTable({
  gpus,
  loading = false,
}: {
  gpus: GpuRecord[];
  loading?: boolean;
}) {
  const columns: TableColumn<GpuRecord>[] = [
    {
      key: "gpu",
      header: "GPU",
      render: (gpu) => (
        <div>
          <div className="font-medium">{gpu.name ?? gpu.id ?? "Unknown GPU"}</div>
          <div className="text-xs text-slate-500">{gpu.id ?? "—"}</div>
        </div>
      ),
    },
    {
      key: "clusterId",
      header: "Cluster",
      render: (gpu) => gpu.clusterId ?? "—",
    },
    {
      key: "model",
      header: "Model",
      render: (gpu) => gpu.model ?? "—",
    },
    {
      key: "memoryMiB",
      header: "Memory",
      render: (gpu) =>
        gpu.memoryMiB == null ? "—" : `${gpu.memoryMiB.toLocaleString()} MiB`,
    },
    {
      key: "health",
      header: "Health",
      render: (gpu) => <StatusBadge status={gpu.health ?? "UNKNOWN"} />,
    },
    {
      key: "allocated",
      header: "Allocation",
      render: (gpu) => (gpu.allocated === true ? "Allocated" : "Available / unknown"),
    },
    {
      key: "utilizationPercent",
      header: "Utilization",
      render: (gpu) =>
        gpu.utilizationPercent == null ? "—" : `${gpu.utilizationPercent.toFixed(1)}%`,
    },
  ];

  return (
    <Table
      columns={columns}
      rows={gpus}
      getRowKey={(gpu, index) => gpu.id ?? `gpu-${index}`}
      loading={loading}
      emptyMessage="No GPUs found."
    />
  );
}