import type { Cluster } from "../../types/capacity";
import { Badge } from "../common/Badge";
import { Table } from "../common/Table";

export function ClusterTable({ clusters }: { clusters: Cluster[] }) {
  return (
    <Table
      caption="Registered provider clusters"
      emptyMessage="No clusters registered yet."
      columns={[
        { key: "name", header: "Cluster" },
        { key: "region", header: "Region" },
        { key: "status", header: "Status" },
        { key: "total", header: "Total GPUs", align: "right" },
        { key: "available", header: "Available GPUs", align: "right" },
      ]}
      rows={clusters.map((cluster) => ({
        id: cluster.id,
        name: (
          <div>
            <p className="font-medium text-slate-900">{cluster.name}</p>
            <p className="text-xs text-slate-500">{cluster.id}</p>
          </div>
        ),
        region: cluster.region,
        status: (
          <Badge variant={
            cluster.status === "ONLINE"
              ? "success"
              : cluster.status === "DEGRADED"
                ? "warning"
                : "neutral"
          }>
            {cluster.status}
          </Badge>
        ),
        total: cluster.gpuCount,
        available: cluster.availableGpuCount,
      }))}
    />
  );
}