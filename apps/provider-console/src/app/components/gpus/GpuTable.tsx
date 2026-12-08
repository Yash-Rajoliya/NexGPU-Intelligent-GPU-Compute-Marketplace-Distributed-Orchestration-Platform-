import type { Gpu } from "../../types/capacity";
import { formatBytes } from "../../utils/formatters";
import { Badge } from "../common/Badge";
import { Table } from "../common/Table";
import { GpuHealth } from "./GpuHealth";

export function GpuTable({ gpus }: { gpus: Gpu[] }) {
  return (
    <Table
      caption="GPU inventory"
      emptyMessage="No GPUs have been reported by your clusters."
      columns={[
        { key: "gpu", header: "GPU" },
        { key: "cluster", header: "Cluster" },
        { key: "memory", header: "Memory", align: "right" },
        { key: "health", header: "Health" },
        { key: "allocation", header: "Allocation" },
      ]}
      rows={gpus.map((gpu) => ({
        id: gpu.id,
        gpu: (
          <div>
            <p className="font-medium text-slate-900">{gpu.model}</p>
            <p className="text-xs text-slate-500">{gpu.name}</p>
          </div>
        ),
        cluster: gpu.clusterId,
        memory: formatBytes(gpu.memoryMiB * 1024 * 1024),
        health: <GpuHealth health={gpu.health} />,
        allocation: <Badge variant={gpu.allocated ? "info" : "success"}>{gpu.allocated ? "Allocated" : "Available"}</Badge>,
      }))}
    />
  );
}