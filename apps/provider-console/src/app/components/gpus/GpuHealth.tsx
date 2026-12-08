import type { GpuHealth as Health } from "../../types/capacity";
import { Badge, type BadgeVariant } from "../common/Badge";

const variants: Record<Health, BadgeVariant> = {
  HEALTHY: "success",
  DEGRADED: "warning",
  UNHEALTHY: "danger",
  UNKNOWN: "neutral",
};

export function GpuHealth({ health }: { health: Health }) {
  return (
    <Badge variant={variants[health]}>
      {health.charAt(0) + health.slice(1).toLowerCase()}
    </Badge>
  );
}