export type BidRow = {
  id: string;
  listingId: string;
  gpuCount: number;
  maxHourlyPrice: number;
  status: string;
  createdAt: string;
};

const badgeStyle: Record<string, string> = {
  ACCEPTED: "bg-emerald-50 text-emerald-700",
  MATCHED: "bg-emerald-50 text-emerald-700",
  REJECTED: "bg-red-50 text-red-700",
  PENDING: "bg-amber-50 text-amber-800",
};

export function BidTable({ items }: { items: BidRow[] }) {
  return (
    <div className="overflow-x-auto rounded-xl border bg-white">
      <table className="w-full min-w-[650px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>{["Bid ID", "Listing", "GPUs", "Max price/hour", "Status", "Created"].map((x) => <th key={x} className="px-4 py-3 font-medium">{x}</th>)}</tr>
        </thead>
        <tbody className="divide-y">
          {items.map((item) => (
            <tr key={item.id}>
              <td className="px-4 py-3 font-mono text-xs">{item.id}</td>
              <td className="px-4 py-3">{item.listingId}</td>
              <td className="px-4 py-3">{item.gpuCount}</td>
              <td className="px-4 py-3">${item.maxHourlyPrice.toFixed(2)}</td>
              <td className="px-4 py-3"><span className={`rounded-full px-2.5 py-1 text-xs ${badgeStyle[item.status.toUpperCase()] ?? "bg-slate-100 text-slate-700"}`}>{item.status}</span></td>
              <td className="px-4 py-3 whitespace-nowrap">{new Date(item.createdAt).toLocaleString()}</td>
            </tr>
          ))}
          {!items.length && <tr><td colSpan={6} className="px-4 py-8 text-center text-slate-500">No bids found.</td></tr>}
        </tbody>
      </table>
    </div>
  );
}