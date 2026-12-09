import { ServiceStatus } from "./ServiceStatus";
import { Table, type TableColumn } from "../common/Table";
import type { OperatorRecord } from "../../providers";

interface ServiceRecord extends OperatorRecord {
  name?: string;
  status?: string;
  version?: string;
  updatedAt?: string;
}

interface ServiceTableProps {
  services: ServiceRecord[];
  loading?: boolean;
  emptyMessage?: string;
}

export function ServiceTable({
  services,
  loading = false,
  emptyMessage = "No services found.",
}: ServiceTableProps) {
  const columns: TableColumn<ServiceRecord>[] = [
    {
      key: "name",
      header: "Service",
      render: (service) => (
        <div>
          <div className="font-medium">{service.name ?? "Unnamed service"}</div>
          <div className="text-xs text-slate-500">{service.id ?? "—"}</div>
        </div>
      ),
    },
    {
      key: "status",
      header: "Status",
      render: (service) => <ServiceStatus status={service.status} />,
    },
    {
      key: "version",
      header: "Version",
      render: (service) => service.version ?? "—",
    },
    {
      key: "updatedAt",
      header: "Last updated",
      render: (service) => service.updatedAt ?? "—",
    },
  ];

  return (
    <Table
      columns={columns}
      rows={services}
      getRowKey={(service, index) => service.id ?? `${service.name ?? "service"}-${index}`}
      loading={loading}
      emptyMessage={emptyMessage}
    />
  );
}