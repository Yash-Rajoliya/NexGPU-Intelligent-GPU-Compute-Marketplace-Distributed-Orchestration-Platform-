const styles: Record<string, string> = {
  RUNNING: "bg-emerald-50 text-emerald-700 ring-emerald-200",
  SUCCEEDED: "bg-blue-50 text-blue-700 ring-blue-200",
  FAILED: "bg-red-50 text-red-700 ring-red-200",
  PENDING: "bg-amber-50 text-amber-800 ring-amber-200",
  QUEUED: "bg-amber-50 text-amber-800 ring-amber-200",
  SUSPENDED: "bg-slate-100 text-slate-700 ring-slate-200",
  CANCELLED: "bg-slate-100 text-slate-700 ring-slate-200",
};

export function WorkloadStatus({ status }: { status: string }) {
  const normalized = status.toUpperCase();
  return (
    <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-medium ring-1 ring-inset ${styles[normalized] ?? "bg-slate-100 text-slate-700 ring-slate-200"}`}>
      {normalized.replaceAll("_", " ")}
    </span>
  );
}