import { StatusBadge } from "../common/StatusBadge";

interface ServiceStatusProps {
  status?: string | null;
}

export function ServiceStatus({ status }: ServiceStatusProps) {
  const normalized = (status ?? "UNKNOWN").toUpperCase();

  const variant =
    ["HEALTHY", "UP", "RUNNING", "AVAILABLE", "OPERATIONAL"].includes(normalized)
      ? "success"
      : ["DEGRADED", "WARNING", "STARTING"].includes(normalized)
        ? "warning"
        : ["DOWN", "UNHEALTHY", "FAILED", "ERROR", "OFFLINE"].includes(normalized)
          ? "danger"
          : "neutral";

  return <StatusBadge status={normalized} variant={variant} />;
}