import { Table, type TableColumn } from "../common/Table";
import { StatusBadge } from "../common/StatusBadge";
import type { OperatorRecord } from "../../providers";

interface IncidentRecord extends OperatorRecord {
  title?: string;
  description?: string;
  message?: string;
  severity?: string;
  status?: string;
  createdAt?: string;
}

export function IncidentTable({
  incidents,
  loading = false,
}: {
  incidents: IncidentRecord[];
  loading?: boolean;
}) {
  const columns: TableColumn<IncidentRecord>[] = [
    {
      key: "incident",
      header: "Incident",
      render: (incident) => (
        <div>
          <div className="font-medium">
            {incident.title ?? incident.name ?? "Untitled incident"}
          </div>
          <div className="max-w-sm truncate text-xs text-slate-500">
            {incident.description ?? incident.message ?? "No description"}
          </div>
        </div>
      ),
    },
    {
      key: "severity",
      header: "Severity",
      render: (incident) => <StatusBadge status={incident.severity ?? "UNKNOWN"} />,
    },
    {
      key: "status",
      header: "Status",
      render: (incident) => <StatusBadge status={incident.status ?? "UNKNOWN"} />,
    },
    {
      key: "createdAt",
      header: "Created",
      render: (incident) => incident.createdAt ?? "—",
    },
  ];

  return (
    <Table
      columns={columns}
      rows={incidents}
      getRowKey={(incident, index) => incident.id ?? `incident-${index}`}
      loading={loading}
      emptyMessage="No incidents found."
    />
  );
}