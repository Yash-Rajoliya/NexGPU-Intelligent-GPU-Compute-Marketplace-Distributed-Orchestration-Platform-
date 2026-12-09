export type IncidentSeverity = "CRITICAL" | "HIGH" | "MEDIUM" | "LOW";
export type IncidentStatus = "OPEN" | "INVESTIGATING" | "MITIGATED" | "RESOLVED";

export interface IncidentTimelineEvent {
  id: string;
  timestamp: string;
  actor: string;
  message: string;
  kind?: "ALERT" | "NOTE" | "ACTION" | "RESOLUTION";
}

export interface OperatorIncident {
  id: string;
  title: string;
  summary: string;
  severity: IncidentSeverity;
  status: IncidentStatus;
  region?: string;
  clusterId?: string;
  nodeId?: string;
  component?: string;
  affectedWorkloads?: number;
  affectedGpus?: number;
  assignee?: string;
  createdAt: string;
  updatedAt: string;
  resolvedAt?: string;
  timeline?: IncidentTimelineEvent[];
}

export interface UpdateIncidentRequest {
  status?: IncidentStatus;
  assignee?: string;
  note?: string;
}