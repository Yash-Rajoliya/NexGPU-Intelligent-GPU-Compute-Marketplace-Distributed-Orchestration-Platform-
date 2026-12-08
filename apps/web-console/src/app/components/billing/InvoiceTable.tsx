import type { Invoice } from "../../types/billing";
import { formatCurrency, formatDate } from "../../utils/formatters";
import { Badge } from "../common/Badge";
import { Button } from "../common/Button";
import { LoadingState } from "../common/LoadingState";
import { ErrorState } from "../common/ErrorState";
import { Table } from "../common/Table";

interface InvoiceTableProps {
  invoices: Invoice[];
  loading?: boolean;
  error?: string | null;
  onView?: (invoice: Invoice) => void;
  onDownload?: (invoice: Invoice) => void;
}

export function InvoiceTable({
  invoices,
  loading = false,
  error = null,
  onView,
  onDownload,
}: InvoiceTableProps) {
  if (loading) return <LoadingState label="Loading invoices…" />;
  if (error) return <ErrorState message={error} />;
  if (!invoices.length) {
    return <p className="py-8 text-center text-sm text-slate-500">No invoices found.</p>;
  }

  return (
    <Table
      columns={[
        { key: "number", header: "Invoice" },
        { key: "period", header: "Billing period" },
        { key: "amount", header: "Amount", align: "right" },
        { key: "status", header: "Status" },
        { key: "issued", header: "Issued" },
        { key: "actions", header: "Actions", align: "right" },
      ]}
      rows={invoices.map((invoice) => ({
        id: invoice.id,
        number: (
          <button
            type="button"
            onClick={() => onView?.(invoice)}
            className="font-medium text-blue-600 hover:text-blue-800"
          >
            {invoice.number}
          </button>
        ),
        period: `${formatDate(invoice.periodStart)} – ${formatDate(invoice.periodEnd)}`,
        amount: (
          <span className="font-medium tabular-nums">
            {formatCurrency(invoice.total, invoice.currency)}
          </span>
        ),
        status: <Badge variant={invoice.status === "paid" ? "success" : invoice.status === "overdue" ? "danger" : "neutral"}>{invoice.status}</Badge>,
        issued: formatDate(invoice.issuedAt),
        actions: (
          <div className="flex justify-end gap-2">
            {onView && <Button size="sm" variant="secondary" onClick={() => onView(invoice)}>View</Button>}
            {onDownload && <Button size="sm" variant="ghost" onClick={() => onDownload(invoice)}>Download</Button>}
          </div>
        ),
      }))}
    />
  );
}