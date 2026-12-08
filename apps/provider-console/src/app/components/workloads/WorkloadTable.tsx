import type { ProviderWorkload } from "../../types/workload";
import { formatDateTime } from "../../utils/formatters";
import { Table } from "../common/Table";
import { WorkloadStatus } from "./WorkloadStatus";

export function WorkloadTable({ workloads }: { workloads: ProviderWorkload[] }) {
  return (
    <Table
      caption="Workloads running on provider infrastructure"
      emptyMessage="No workloads have been assigned to your clusters."
      columns={[
        { key: "name", header: "Workload" },
        { key: "cluster", header: "Cluster" },
        { key: "gpus", header: "GPUs", align: "right" },
        { key: "status", header: "Status" },
        { key: "started", header: "Started" },
      ]}
      rows={workloads.map((workload) => ({
        id: workload.id,
        name: (
          <div>
            <p className="font-medium text-slate-900">{workload.name}</p>
            <p className="text-xs text-slate-500">{workload.id}</p>
          </div>
        ),
        cluster: workload.clusterName ?? workload.clusterId ?? "Unassigned",
        gpus: workload.gpuCount,
        status: <WorkloadStatus status={workload.status} />,
        started: formatDateTime(workload.startedAt),
      }))}
    />
  );
}