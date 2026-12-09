type StatusVariant = "success" | "warning" | "danger" | "info" | "neutral";

interface StatusBadgeProps {
  status: string;
  variant?: StatusVariant;
  className?: string;
}

const styles: Record<StatusVariant, string> = {
  success: "bg-green-100 text-green-800",
  warning: "bg-amber-100 text-amber-800",
  danger: "bg-red-100 text-red-800",
  info: "bg-blue-100 text-blue-800",
  neutral: "bg-slate-100 text-slate-700",
};

function inferVariant(status: string): StatusVariant {
  const value = status.toUpperCase();

  if (
    ["ACTIVE", "HEALTHY", "ONLINE", "RUNNING", "SUCCEEDED", "COMPLETED", "SETTLED", "AVAILABLE", "OPERATIONAL", "UP"].includes(value)
  ) return "success";

  if (
    ["PENDING", "QUEUED", "SCHEDULED", "DEGRADED", "WARNING", "PROVISIONING", "CHECKPOINTING", "IN_PROGRESS"].includes(value)
  ) return "warning";

  if (
    ["FAILED", "ERROR", "REJECTED", "SUSPENDED", "OFFLINE", "UNHEALTHY", "CANCELLED", "DOWN", "OVERDUE"].includes(value)
  ) return "danger";

  if (["INFO", "ACCEPTED"].includes(value)) return "info";

  return "neutral";
}

export function StatusBadge({
  status,
  variant,
  className = "",
}: StatusBadgeProps) {
  const safeStatus = status.trim() || "UNKNOWN";
  const resolvedVariant = variant ?? inferVariant(safeStatus);

  return (
    <span
      className={[
        "inline-flex max-w-full items-center rounded-full px-2.5 py-1 text-xs font-medium",
        styles[resolvedVariant],
        className,
      ].join(" ")}
    >
      {safeStatus.replaceAll("_", " ")}
    </span>
  );
}