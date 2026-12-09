import { Table, type TableColumn } from "../common/Table";
import { StatusBadge } from "../common/StatusBadge";
import type { OperatorRecord } from "../../providers";

interface WorkloadRecord extends OperatorRecord {
  tenantId?: string;
  clusterId?: string;
  status?: string;
  createdAt?: string;
}

export function WorkloadTable({
  workloads,
  loading = false,
}: {
  workloads: WorkloadRecord[];
  loading?: boolean;
}) {
  const columns: TableColumn<WorkloadRecord>[] = [
    {
      key: "name",
      header: "Workload",
      render: (workload) => (
        <div>
          <div className="font-medium">{workload.name ?? "Unnamed workload"}</div>
          <div className="text-xs text-slate-500">{workload.id ?? "—"}</div>
        </div>
      ),
    },
    {
      key: "tenantId",
      header: "Tenant",
      render: (workload) => workload.tenantId ?? "—",
    },
    {
      key: "status",
      header: "Status",
      render: (workload) => <StatusBadge status={workload.status ?? "UNKNOWN"} />,
    },
    {
      key: "clusterId",
      header: "Cluster",
      render: (workload) => workload.clusterId ?? "—",
    },
    {
      key: "createdAt",
      header: "Created",
      render: (workload) => workload.createdAt ?? "—",
    },
  ];

  return (
    <Table
      columns={columns}
      rows={workloads}
      getRowKey={(workload, index) => workload.id ?? `workload-${index}`}
      loading={loading}
      emptyMessage="No workloads found."
    />
  );
}