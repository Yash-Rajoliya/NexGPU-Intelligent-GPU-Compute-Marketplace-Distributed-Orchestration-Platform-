export function Loading({
  label = "Loading provider telemetry…",
  rows = 3,
  compact = false,
  className = "",
}: {
  label?: string;
  rows?: number;
  compact?: boolean;
  className?: string;
}) {
  if (compact) {
    return (
      <span
        role="status"
        aria-live="polite"
        className={`inline-flex items-center gap-2 text-sm text-slate-500 ${className}`}
      >
        <span
          aria-hidden="true"
          className="h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-slate-900"
        />
        <span>{label}</span>
      </span>
    );
  }

  return (
    <div
      role="status"
      aria-live="polite"
      className={`rounded-xl border border-slate-200 bg-white p-5 ${className}`}
    >
      <div className="flex items-center gap-2.5 text-sm font-medium text-slate-700">
        <span
          aria-hidden="true"
          className="h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-slate-900"
        />
        <span>{label}</span>
      </div>
      <div className="mt-4 space-y-3">
        {Array.from({ length: Math.max(1, rows) }).map((_, idx) => (
          <div
            key={idx}
            className="h-4 animate-pulse rounded bg-slate-100"
            style={{ width: `${Math.max(45, 95 - idx * 14)}%` }}
          />
        ))}
      </div>
    </div>
  );
}