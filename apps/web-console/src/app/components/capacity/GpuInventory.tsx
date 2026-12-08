export type GpuRow = {
  id: string;
  model: string;
  nodeId: string;
  clusterId: string;
  memoryMiB: number;
  health: string;
  allocated: boolean;
};

export function GpuInventory({ items }: { items: GpuRow[] }) {
  return (
    <section className="overflow-x-auto rounded-xl border bg-white">
      <div className="border-b p-5">
        <h2 className="font-semibold">GPU inventory</h2>
        <p className="mt-1 text-sm text-slate-500">Reported capacity and health for registered GPUs.</p>
      </div>
      <table className="w-full min-w-[720px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>{["GPU", "Model", "Node / cluster", "Memory", "Health", "Allocation"].map((x) => <th key={x} className="px-4 py-3 font-medium">{x}</th>)}</tr>
        </thead>
        <tbody className="divide-y">
          {items.map((gpu) => (
            <tr key={gpu.id}>
              <td className="px-4 py-3 font-mono text-xs">{gpu.id}</td>
              <td className="px-4 py-3">{gpu.model}</td>
              <td className="px-4 py-3">
                <p>{gpu.nodeId}</p><p className="mt-0.5 text-xs text-slate-500">{gpu.clusterId}</p>
              </td>
              <td className="px-4 py-3">{(gpu.memoryMiB / 1024).toFixed(1)} GiB</td>
              <td className="px-4 py-3">{gpu.health}</td>
              <td className="px-4 py-3">{gpu.allocated ? "Allocated" : "Available"}</td>
            </tr>
          ))}
          {!items.length && <tr><td colSpan={6} className="px-4 py-8 text-center text-slate-500">No GPU inventory available.</td></tr>}
        </tbody>
      </table>
    </section>
  );
}