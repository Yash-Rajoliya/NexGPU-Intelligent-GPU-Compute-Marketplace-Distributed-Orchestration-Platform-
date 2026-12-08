import type { ProviderProfile } from "../../providers";
import { Badge, type BadgeVariant } from "../common/Badge";
import { Card } from "../common/Card";

const statusConfig: Record<
  ProviderProfile["status"],
  { label: string; variant: BadgeVariant; description: string }
> = {
  PENDING: {
    label: "Pending review",
    variant: "warning",
    description: "Your provider registration is awaiting review.",
  },
  ACTIVE: {
    label: "Active",
    variant: "success",
    description: "Your provider account is active.",
  },
  SUSPENDED: {
    label: "Suspended",
    variant: "danger",
    description: "Provider operations are suspended. Contact platform support.",
  },
  REJECTED: {
    label: "Rejected",
    variant: "danger",
    description: "Your registration was rejected. Review the platform's feedback.",
  },
};

export function ProviderStatus({ status }: { status: ProviderProfile["status"] }) {
  const config = statusConfig[status];

  return (
    <Card title="Account status">
      <div className="flex flex-wrap items-center gap-3">
        <Badge variant={config.variant}>{config.label}</Badge>
        <p className="text-sm text-slate-600">{config.description}</p>
      </div>
    </Card>
  );
}