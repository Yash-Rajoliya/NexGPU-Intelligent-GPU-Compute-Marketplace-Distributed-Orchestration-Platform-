export type ClusterRow = {
  id: string;
  name: string;
  providerId: string;
  region: string;
  status: string;
  totalGpus: number;
  availableGpus: number;
};

export function ClusterTable({ items }: { items: ClusterRow[] }) {
  return (
    <div className="overflow-x-auto rounded-xl border bg-white">
      <table className="w-full min-w-[700px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>{["Cluster", "Provider", "Region", "Status", "Total GPUs", "Available GPUs"].map((x) => <th key={x} className="px-4 py-3 font-medium">{x}</th>)}</tr>
        </thead>
        <tbody className="divide-y">
          {items.map((cluster) => (
            <tr key={cluster.id}>
              <td className="px-4 py-3">
                <p className="font-medium">{cluster.name}</p>
                <p className="text-xs text-slate-500">{cluster.id}</p>
              </td>
              <td className="px-4 py-3">{cluster.providerId}</td>
              <td className="px-4 py-3">{cluster.region}</td>
              <td className="px-4 py-3">{cluster.status}</td>
              <td className="px-4 py-3">{cluster.totalGpus}</td>
              <td className="px-4 py-3">{cluster.availableGpus}</td>
            </tr>
          ))}
          {!items.length && <tr><td colSpan={6} className="px-4 py-8 text-center text-slate-500">No clusters found.</td></tr>}
        </tbody>
      </table>
    </div>
  );
}