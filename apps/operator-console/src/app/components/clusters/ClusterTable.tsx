import { Table, type TableColumn } from "../common/Table";
import { StatusBadge } from "../common/StatusBadge";
import type { OperatorRecord } from "../../providers";

interface ClusterRecord extends OperatorRecord {
  providerId?: string;
  region?: string;
  status?: string;
  gpuCount?: number;
  availableGpuCount?: number;
}

export function ClusterTable({
  clusters,
  loading = false,
}: {
  clusters: ClusterRecord[];
  loading?: boolean;
}) {
  const columns: TableColumn<ClusterRecord>[] = [
    {
      key: "name",
      header: "Cluster",
      render: (cluster) => (
        <div>
          <div className="font-medium">{cluster.name ?? "Unnamed cluster"}</div>
          <div className="text-xs text-slate-500">{cluster.id ?? "—"}</div>
        </div>
      ),
    },
    {
      key: "providerId",
      header: "Provider ID",
      render: (cluster) => cluster.providerId ?? "—",
    },
    {
      key: "region",
      header: "Region",
      render: (cluster) => cluster.region ?? "—",
    },
    {
      key: "capacity",
      header: "GPU capacity",
      render: (cluster) =>
        `${cluster.availableGpuCount ?? "—"} available / ${cluster.gpuCount ?? "—"} total`,
    },
    {
      key: "status",
      header: "Status",
      render: (cluster) => <StatusBadge status={cluster.status ?? "UNKNOWN"} />,
    },
  ];

  return (
    <Table
      columns={columns}
      rows={clusters}
      getRowKey={(cluster, index) => cluster.id ?? `cluster-${index}`}
      loading={loading}
      emptyMessage="No clusters found."
    />
  );
}