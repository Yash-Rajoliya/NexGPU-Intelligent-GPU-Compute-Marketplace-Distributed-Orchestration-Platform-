import { WorkloadStatus } from "./WorkloadStatus";
import type { ReactNode } from "react";

export type WorkloadRow = {
  id: string;
  name?: string;
  status: string;
  gpuCount: number;
  createdAt: string;
  region?: string;
};

export function WorkloadTable({
  items,
  renderLink,
}: {
  items: WorkloadRow[];
  renderLink?: (item: WorkloadRow) => ReactNode;
}) {
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
      <table className="w-full min-w-[680px] text-left text-sm">
        <thead className="bg-slate-50 text-slate-600">
          <tr>
            {["Workload", "Status", "GPUs", "Region", "Created", ""].map((label) => (
              <th key={label} className="px-4 py-3 font-medium">{label}</th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {items.map((item) => (
            <tr key={item.id} className="hover:bg-slate-50">
              <td className="px-4 py-3">
                <p className="font-medium text-slate-900">{item.name || item.id}</p>
                <p className="mt-0.5 max-w-56 truncate text-xs text-slate-500">{item.id}</p>
              </td>
              <td className="px-4 py-3"><WorkloadStatus status={item.status} /></td>
              <td className="px-4 py-3">{item.gpuCount}</td>
              <td className="px-4 py-3">{item.region || "—"}</td>
              <td className="px-4 py-3 whitespace-nowrap">{new Date(item.createdAt).toLocaleString()}</td>
              <td className="px-4 py-3">{renderLink?.(item)}</td>
            </tr>
          ))}
          {!items.length && (
            <tr><td colSpan={6} className="px-4 py-10 text-center text-slate-500">No workloads found.</td></tr>
          )}
        </tbody>
      </table>
    </div>
  );
}