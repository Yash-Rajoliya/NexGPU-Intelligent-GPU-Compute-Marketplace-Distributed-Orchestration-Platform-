export type Invoice = {
  id: string;
  invoiceNumber?: string;
  status: string;
  currency: string;
  subtotal: number;
  tax: number;
  total: number;
  issuedAt?: string;
  dueAt?: string;
};

export function InvoiceSummary({ invoices }: { invoices: Invoice[] }) {
  return (
    <section className="overflow-x-auto rounded-xl border bg-white">
      <div className="border-b p-5">
        <h2 className="font-semibold">Invoices</h2>
        <p className="mt-1 text-sm text-slate-500">Amounts are shown in the currency returned by the billing service.</p>
      </div>
      <table className="w-full min-w-[720px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>{["Invoice", "Status", "Subtotal", "Tax", "Total", "Issued", "Due"].map((x) => <th key={x} className="px-4 py-3 font-medium">{x}</th>)}</tr>
        </thead>
        <tbody className="divide-y">
          {invoices.map((invoice) => (
            <tr key={invoice.id}>
              <td className="px-4 py-3">
                <p className="font-medium">{invoice.invoiceNumber || invoice.id}</p>
                <p className="text-xs text-slate-500">{invoice.id}</p>
              </td>
              <td className="px-4 py-3">{invoice.status}</td>
              <td className="px-4 py-3">{invoice.currency} {invoice.subtotal.toFixed(2)}</td>
              <td className="px-4 py-3">{invoice.currency} {invoice.tax.toFixed(2)}</td>
              <td className="px-4 py-3 font-medium">{invoice.currency} {invoice.total.toFixed(2)}</td>
              <td className="px-4 py-3 whitespace-nowrap">{invoice.issuedAt ? new Date(invoice.issuedAt).toLocaleDateString() : "—"}</td>
              <td className="px-4 py-3 whitespace-nowrap">{invoice.dueAt ? new Date(invoice.dueAt).toLocaleDateString() : "—"}</td>
            </tr>
          ))}
          {!invoices.length && <tr><td colSpan={7} className="px-4 py-8 text-center text-slate-500">No invoices found.</td></tr>}
        </tbody>
      </table>
    </section>
  );
}