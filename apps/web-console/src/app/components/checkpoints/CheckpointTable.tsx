export type CheckpointRow = {
  id: string;
  workloadId: string;
  status: string;
  sizeBytes: number;
  createdAt: string;
  checksumSha256?: string;
};

function formatBytes(bytes: number): string {
  if (!Number.isFinite(bytes) || bytes < 0) return "—";
  if (bytes < 1024) return `${bytes} B`;
  const units = ["KiB", "MiB", "GiB", "TiB"];
  let value = bytes / 1024;
  let unit = 0;
  while (value >= 1024 && unit < units.length - 1) {
    value /= 1024;
    unit++;
  }
  return `${value.toFixed(1)} ${units[unit]}`;
}

export function CheckpointTable({ items }: { items: CheckpointRow[] }) {
  return (
    <div className="overflow-x-auto rounded-xl border bg-white">
      <table className="w-full min-w-[720px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>{["Checkpoint", "Workload", "Status", "Size", "Created", "SHA-256"].map((x) => <th key={x} className="px-4 py-3 font-medium">{x}</th>)}</tr>
        </thead>
        <tbody className="divide-y">
          {items.map((checkpoint) => (
            <tr key={checkpoint.id}>
              <td className="px-4 py-3 font-mono text-xs">{checkpoint.id}</td>
              <td className="px-4 py-3">{checkpoint.workloadId}</td>
              <td className="px-4 py-3">{checkpoint.status}</td>
              <td className="px-4 py-3">{formatBytes(checkpoint.sizeBytes)}</td>
              <td className="px-4 py-3 whitespace-nowrap">{new Date(checkpoint.createdAt).toLocaleString()}</td>
              <td className="max-w-48 truncate px-4 py-3 font-mono text-xs" title={checkpoint.checksumSha256}>{checkpoint.checksumSha256 || "—"}</td>
            </tr>
          ))}
          {!items.length && <tr><td colSpan={6} className="px-4 py-8 text-center text-slate-500">No checkpoints found.</td></tr>}
        </tbody>
      </table>
    </div>
  );
}