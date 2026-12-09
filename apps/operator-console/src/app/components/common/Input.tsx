import type { InputHTMLAttributes } from "react";

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  error?: string;
  hint?: string;
}

export function Input({
  label,
  error,
  hint,
  id,
  className = "",
  ...props
}: InputProps) {
  const generatedId = id ?? props.name;
  const errorId = error && generatedId ? `${generatedId}-error` : undefined;
  const hintId = hint && generatedId ? `${generatedId}-hint` : undefined;

  const describedBy = [hintId, errorId].filter(Boolean).join(" ") || undefined;

  return (
    <div className="w-full">
      <label
        htmlFor={generatedId}
        className="mb-1.5 block text-sm font-medium text-slate-800"
      >
        {label}
      </label>
      <input
        {...props}
        id={generatedId}
        aria-invalid={Boolean(error)}
        aria-describedby={describedBy}
        className={[
          "w-full rounded-lg border bg-white px-3 py-2 text-sm text-slate-900",
          "placeholder:text-slate-400 focus:border-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-100",
          error ? "border-red-500" : "border-slate-300",
          "disabled:cursor-not-allowed disabled:bg-slate-100",
          className,
        ].join(" ")}
      />
      {hint && !error && (
        <p id={hintId} className="mt-1 text-xs text-slate-500">
          {hint}
        </p>
      )}
      {error && (
        <p id={errorId} role="alert" className="mt-1 text-xs text-red-700">
          {error}
        </p>
      )}
    </div>
  );
}