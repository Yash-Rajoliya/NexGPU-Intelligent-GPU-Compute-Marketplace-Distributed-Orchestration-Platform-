import { Table, type TableColumn } from "../common/Table";
import type { OperatorRecord } from "../../providers";

interface AuditRecord extends OperatorRecord {
  timestamp?: string;
  actorId?: string;
  actorEmail?: string;
  action?: string;
  eventType?: string;
  resourceType?: string;
  resourceId?: string;
  result?: string;
}

export function AuditLogTable({
  logs,
  loading = false,
}: {
  logs: AuditRecord[];
  loading?: boolean;
}) {
  const columns: TableColumn<AuditRecord>[] = [
    {
      key: "timestamp",
      header: "Timestamp",
      render: (log) => {
        const value = log.createdAt ?? log.timestamp;
        if (!value) return "—";
        const date = new Date(value);
        return Number.isNaN(date.getTime()) ? value : date.toLocaleString();
      },
    },
    {
      key: "actor",
      header: "Actor",
      render: (log) => log.actorEmail ?? log.actorId ?? "—",
    },
    {
      key: "action",
      header: "Action",
      render: (log) => log.action ?? log.eventType ?? "—",
    },
    {
      key: "resource",
      header: "Resource",
      render: (log) =>
        [log.resourceType, log.resourceId].filter(Boolean).join(" / ") || "—",
    },
    {
      key: "result",
      header: "Result",
      render: (log) => log.result ?? log.status ?? "—",
    },
  ];

  return (
    <Table
      columns={columns}
      rows={logs}
      getRowKey={(log, index) => log.id ?? `audit-${index}`}
      loading={loading}
      emptyMessage="No audit entries found."
    />
  );
}