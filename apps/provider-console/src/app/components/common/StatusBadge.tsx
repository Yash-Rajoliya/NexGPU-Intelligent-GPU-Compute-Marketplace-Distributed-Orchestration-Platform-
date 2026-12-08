export type ProviderBadgeTone =
  | "neutral"
  | "success"
  | "warning"
  | "danger"
  | "info";

const toneClasses: Record<ProviderBadgeTone, string> = {
  neutral: "border-slate-200 bg-slate-100 text-slate-700",
  success: "border-emerald-200 bg-emerald-50 text-emerald-700",
  warning: "border-amber-200 bg-amber-50 text-amber-700",
  danger: "border-red-200 bg-red-50 text-red-700",
  info: "border-blue-200 bg-blue-50 text-blue-700",
};

const dotClasses: Record<ProviderBadgeTone, string> = {
  neutral: "bg-slate-400",
  success: "bg-emerald-500",
  warning: "bg-amber-500",
  danger: "bg-red-500",
  info: "bg-blue-500",
};

function inferTone(status: string): ProviderBadgeTone {
  const normalized = status.trim().toUpperCase();

  if (
    [
      "ONLINE",
      "CONNECTED",
      "HEALTHY",
      "ACTIVE",
      "READY",
      "SETTLED",
      "PAID",
      "VERIFIED",
    ].includes(normalized)
  ) {
    return "success";
  }

  if (
    [
      "DEGRADED",
      "DRAINING",
      "CORDONED",
      "PENDING",
      "RECONNECTING",
      "MAINTENANCE",
    ].includes(normalized)
  ) {
    return "warning";
  }

  if (
    [
      "OFFLINE",
      "DISCONNECTED",
      "UNHEALTHY",
      "FAILED",
      "ERROR",
      "SUSPENDED",
    ].includes(normalized)
  ) {
    return "danger";
  }

  if (["ALLOCATED", "BUSY", "SYNCING", "PROVISIONING"].includes(normalized)) {
    return "info";
  }

  return "neutral";
}

export function StatusBadge({
  status,
  tone,
  showDot = true,
  className = "",
}: {
  status: string;
  tone?: ProviderBadgeTone;
  showDot?: boolean;
  className?: string;
}) {
  const resolvedTone = tone ?? inferTone(status);
  const label = status.replaceAll("_", " ");

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-xs font-medium ${toneClasses[resolvedTone]} ${className}`}
    >
      {showDot && (
        <span
          aria-hidden="true"
          className={`h-1.5 w-1.5 rounded-full ${dotClasses[resolvedTone]}`}
        />
      )}
      <span className="truncate">{label}</span>
    </span>
  );
}