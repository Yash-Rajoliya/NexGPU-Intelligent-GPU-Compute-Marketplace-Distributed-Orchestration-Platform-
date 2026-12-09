import type { SelectHTMLAttributes } from "react";

export interface SelectOption {
  label: string;
  value: string;
  disabled?: boolean;
}

interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label: string;
  options: SelectOption[];
  placeholder?: string;
  error?: string;
}

export function Select({
  label,
  options,
  placeholder = "Select an option",
  error,
  id,
  className = "",
  ...props
}: SelectProps) {
  const generatedId = id ?? props.name;
  const errorId = error && generatedId ? `${generatedId}-error` : undefined;

  return (
    <div className="w-full">
      <label
        htmlFor={generatedId}
        className="mb-1.5 block text-sm font-medium text-slate-800"
      >
        {label}
      </label>
      <select
        {...props}
        id={generatedId}
        aria-invalid={Boolean(error)}
        aria-describedby={errorId}
        className={[
          "w-full rounded-lg border bg-white px-3 py-2 text-sm text-slate-900",
          "focus:border-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-100",
          error ? "border-red-500" : "border-slate-300",
          "disabled:cursor-not-allowed disabled:bg-slate-100",
          className,
        ].join(" ")}
      >
        <option value="">{placeholder}</option>
        {options.map((option) => (
          <option
            key={option.value}
            value={option.value}
            disabled={option.disabled}
          >
            {option.label}
          </option>
        ))}
      </select>
      {error && (
        <p id={errorId} role="alert" className="mt-1 text-xs text-red-700">
          {error}
        </p>
      )}
    </div>
  );
}