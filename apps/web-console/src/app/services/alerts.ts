import type { Alert } from "../types/user";
import { apiRequest } from "./api";

export function listAlerts(): Promise<Alert[]> {
  return apiRequest<Alert[]>("/v1/alerts");
}

export function acknowledgeAlert(id: string): Promise<Alert> {
  return apiRequest<Alert>(
    `/v1/alerts/${encodeURIComponent(id)}/acknowledge`,
    { method: "POST" },
  );
}