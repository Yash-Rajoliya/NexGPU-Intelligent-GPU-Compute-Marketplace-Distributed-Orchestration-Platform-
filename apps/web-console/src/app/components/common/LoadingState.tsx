interface LoadingStateProps {
  label?: string;
  rows?: number;
}

export function LoadingState({ label = "Loading…", rows = 3 }: LoadingStateProps) {
  return (
    <div role="status" aria-live="polite" className="space-y-3 py-4">
      <span className="flex items-center gap-3 text-sm text-slate-500">
        <span className="h-5 w-5 animate-spin rounded-full border-2 border-blue-600 border-r-transparent" />
        {label}
      </span>
      {Array.from({ length: Math.max(0, Math.min(rows, 8)) }, (_, index) => (
        <div key={index} className="h-10 animate-pulse rounded-lg bg-slate-100" />
      ))}
    </div>
  );
}