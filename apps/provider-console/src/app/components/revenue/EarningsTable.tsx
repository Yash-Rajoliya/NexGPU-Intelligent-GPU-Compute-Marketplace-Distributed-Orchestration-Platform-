import { formatCurrency, formatDateTime } from "../../utils/formatters";
import { Badge } from "../common/Badge";
import { Table } from "../common/Table";

export interface Earning {
  id: string;
  description: string;
  amount: number;
  status: "PENDING" | "SETTLED" | "FAILED" | "REVERSED";
  createdAt: string;
  settledAt?: string | null;
}

interface EarningsTableProps {
  earnings: Earning[];
  currency: string;
}

export function EarningsTable({ earnings, currency }: EarningsTableProps) {
  return (
    <Table
      caption="Provider earnings and settlements"
      emptyMessage="No earnings transactions found."
      columns={[
        { key: "description", header: "Description" },
        { key: "amount", header: "Amount", align: "right" },
        { key: "status", header: "Status" },
        { key: "created", header: "Created" },
        { key: "settled", header: "Settled" },
      ]}
      rows={earnings.map((earning) => ({
        id: earning.id,
        description: (
          <div>
            <p className="font-medium text-slate-900">{earning.description}</p>
            <p className="text-xs text-slate-500">{earning.id}</p>
          </div>
        ),
        amount: (
          <span className="font-medium tabular-nums">
            {formatCurrency(earning.amount, currency)}
          </span>
        ),
        status: (
          <Badge variant={
            earning.status === "SETTLED"
              ? "success"
              : earning.status === "FAILED" || earning.status === "REVERSED"
                ? "danger"
                : "warning"
          }>
            {earning.status}
          </Badge>
        ),
        created: formatDateTime(earning.createdAt),
        settled: formatDateTime(earning.settledAt),
      }))}
    />
  );
}