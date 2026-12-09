import { operatorApiRequest } from "./api";
import type {
  IncidentStatus,
  OperatorIncident,
  UpdateIncidentRequest,
} from "../types/incidents";

export function listIncidents(
  status?: IncidentStatus | "ALL",
  token?: string | null,
  signal?: AbortSignal,
): Promise<OperatorIncident[]> {
  const query = status && status !== "ALL" ? `?status=${encodeURIComponent(status)}` : "";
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