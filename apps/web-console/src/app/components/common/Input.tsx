import type { InputHTMLAttributes, ReactNode } from "react";

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  hint?: string;
  leading?: ReactNode;
}

export function Input({
  label,
  error,
  hint,
  leading,
  id,
  className = "",
  ...props
}: InputProps) {
  const inputId = id ?? props.name ?? `input-${label?.toLowerCase().replace(/\s+/g, "-") ?? "field"}`;
  const errorId = `${inputId}-error`;
  const hintId = `${inputId}-hint`;

  return (
    <div className="w-full">
      {label && (
        <label htmlFor={inputId} className="mb-1.5 block text-sm font-medium text-slate-700">
          {label}
        </label>
      )}
      <div className="relative">
        {leading && (
          <span className="absolute inset-y-0 left-3 flex items-center text-slate-400">
            {leading}
          </span>
        )}
        <input
          {...props}
          id={inputId}
          aria-invalid={Boolean(error) || undefined}
          aria-describedby={[error ? errorId : "", hint ? hintId : ""].filter(Boolean).join(" ") || undefined}
          className={[
            "block w-full rounded-lg border bg-white px-3 py-2 text-sm text-slate-900",
            "placeholder:text-slate-400 focus:outline-none focus:ring-2",
            "disabled:cursor-not-allowed disabled:bg-slate-100",
            error
              ? "border-red-400 focus:border-red-500 focus:ring-red-100"
              : "border-slate-300 focus:border-blue-500 focus:ring-blue-100",
            leading ? "pl-10" : "",
            className,
          ].join(" ")}
        />
      </div>
      {hint && !error && <p id={hintId} className="mt-1 text-xs text-slate-500">{hint}</p>}
      {error && <p id={errorId} role="alert" className="mt-1 text-xs text-red-600">{error}</p>}
    </div>
  );
}