import { Table, type TableColumn } from "../common/Table";
import { ProviderStatus } from "./ProviderStatus";
import type { OperatorRecord } from "../../providers";

interface ProviderRecord extends OperatorRecord {
  name?: string;
  region?: string;
  status?: string;
  createdAt?: string;
}

interface ProviderTableProps {
  providers: ProviderRecord[];
  loading?: boolean;
  emptyMessage?: string;
}

export function ProviderTable({
  providers,
  loading = false,
  emptyMessage = "No providers found.",
}: ProviderTableProps) {
  const columns: TableColumn<ProviderRecord>[] = [
    {
      key: "provider",
      header: "Provider",
      render: (provider) => (
        <div>
          <div className="font-medium">{provider.name ?? "Unnamed provider"}</div>
          <div className="text-xs text-slate-500">{provider.id ?? "—"}</div>
        </div>
      ),
    },
    {
      key: "region",
      header: "Region",
      render: (provider) => provider.region ?? "—",
    },
    {
      key: "status",
      header: "Status",
      render: (provider) => <ProviderStatus status={provider.status} />,
    },
    {
      key: "createdAt",
      header: "Created",
      render: (provider) => provider.createdAt ?? "—",
    },
  ];

  return (
    <Table
      columns={columns}
      rows={providers}
      getRowKey={(provider, index) => provider.id ?? `provider-${index}`}
      loading={loading}
      emptyMessage={emptyMessage}
    />
  );
}