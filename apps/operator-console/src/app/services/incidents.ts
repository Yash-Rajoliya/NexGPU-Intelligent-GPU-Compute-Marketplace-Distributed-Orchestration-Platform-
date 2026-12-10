import { operatorApiRequest } from "./api";
import type {
  IncidentSeverity,
  IncidentStatus,
  OperatorIncident,
  UpdateIncidentRequest,
} from "../types/incidents";

export interface IncidentFilterParams {
  status?: IncidentStatus | "ALL";
  severity?: IncidentSeverity | "ALL";
  region?: string;
  search?: string;
}

export function listIncidents(
  filterOrStatus?: IncidentFilterParams | IncidentStatus | "ALL",
  token?: string | null,
  signal?: AbortSignal,
): Promise<OperatorIncident[]> {
  const filter: IncidentFilterParams =
    typeof filterOrStatus === "string" || filterOrStatus === undefined
      ? { status: filterOrStatus }
      : filterOrStatus;

  const params = new URLSearchParams();
  if (filter.status && filter.status !== "ALL") {
    params.set("status", filter.status);
  }
  if (filter.severity && filter.severity !== "ALL") {
    params.set("severity", filter.severity);
  }
  if (filter.region && filter.region.trim() && filter.region.toUpperCase() !== "ALL") {
    params.set("region", filter.region.trim());
  }
  if (filter.search && filter.search.trim()) {
    params.set("search", filter.search.trim());
  }

  const query = params.size ? `?${params.toString()}` : "";
  return operatorApiRequest<OperatorIncident[]>(`/v1/ops/incidents${query}`, {
    token,
    signal,
    dedupeKey: `GET:/v1/ops/incidents${query}:${token ?? ""}`,
  });
}

export function getIncident(
  incidentId: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<OperatorIncident> {
  return operatorApiRequest<OperatorIncident>(
    `/v1/ops/incidents/${encodeURIComponent(incidentId)}`,
    {
      token,
      signal,
      dedupeKey: `GET:/v1/ops/incidents/${encodeURIComponent(incidentId)}:${token ?? ""}`,
    },
  );
}

export function updateIncident(
  incidentId: string,
  payload: UpdateIncidentRequest,
  token?: string | null,
  signal?: AbortSignal,
): Promise<OperatorIncident> {
  return operatorApiRequest<OperatorIncident>(
    `/v1/ops/incidents/${encodeURIComponent(incidentId)}`,
    {
      method: "PATCH",
      token,
      body: payload,
      signal,
    },
  );
}

export function resolveIncident(
  incidentId: string,
  note?: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<OperatorIncident> {
  return operatorApiRequest<OperatorIncident>(
    `/v1/ops/incidents/${encodeURIComponent(incidentId)}/resolve`,
    {
      method: "POST",
      token,
      body: note ? { note } : {},
      signal,
    },
  );
}