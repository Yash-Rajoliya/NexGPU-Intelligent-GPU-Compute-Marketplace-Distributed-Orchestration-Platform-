import { StatusBadge } from "../common/StatusBadge";

export function ProviderStatus({ status }: { status?: string | null }) {
  const normalized = (status ?? "UNKNOWN").toUpperCase();

  const variant =
    normalized === "ACTIVE" || normalized === "APPROVED"
      ? "success"
      : normalized === "PENDING" || normalized === "INACTIVE"
        ? "warning"
        : normalized === "SUSPENDED" || normalized === "REJECTED"
          ? "danger"
          : "neutral";

  return <StatusBadge status={normalized} variant={variant} />;
}