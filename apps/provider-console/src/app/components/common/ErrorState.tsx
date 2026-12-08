import type { ReactNode } from "react";

export function ErrorState({
  title = "Unable to load data",
  message,
  onRetry,
  retryLabel = "Retry",
  action,
  className = "",
}: {
  title?: string;
  message: string;
  onRetry?: () => void;
  retryLabel?: string;
  action?: ReactNode;
  className?: string;
}) {
  return (
    <div
      role="alert"
      className={`rounded-xl border border-red-200 bg-red-50/60 p-5 text-slate-900 ${className}`}
    >
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div className="min-w-0 flex-1">
          <h3 className="text-sm font-semibold text-red-900">{title}</h3>
          <p className="mt-1 text-sm text-red-800/90">{message}</p>
        </div>

        {(onRetry || action) && (
          <div className="flex shrink-0 items-center gap-2">
            {onRetry && (
              <button
                type="button"
                onClick={onRetry}
                className="rounded-lg border border-red-300 bg-white px-3 py-1.5 text-xs font-medium text-red-800 transition hover:bg-red-100/70"
              >
                {retryLabel}
              </button>
            )}
            {action}
          </div>
        )}
      </div>
    </div>
  );
}