import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import * as incidentsService from "../services/incidents";
import type {
  IncidentSeverity,
  IncidentStatus,
  OperatorIncident,
} from "../types/incidents";
import { operatorStore } from "../store/operatorStore";
import { IncidentTable } from "../components/incidents/IncidentTable";
import { IncidentDetails } from "../components/incidents/IncidentDetails";
import { Loading } from "../components/common/Loading";
import { ErrorState } from "../components/common/ErrorState";

export function IncidentsPage() {
  const [incidents, setIncidents] = useState<OperatorIncident[]>([]);
  const [statusFilter, setStatusFilter] = useState<IncidentStatus | "ALL">("ALL");
  const [severityFilter, setSeverityFilter] = useState<IncidentSeverity | "ALL">(
    "ALL",
  );
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const seqRef = useRef(0);
  const abortRef = useRef<AbortController | null>(null);

  const load = useCallback(async () => {
    abortRef.current?.abort();
    const controller = new AbortController();
    abortRef.current = controller;
    const seq = ++seqRef.current;

    setLoading(true);
    setError(null);

    try {
      const token = operatorStore.getState().accessToken;
      const items = await incidentsService.listIncidents(
        { status: statusFilter, severity: severityFilter },
        token,
        controller.signal,
      );
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setIncidents(items);
      operatorStore.markRefreshed();
    } catch (err) {
      if (seq !== seqRef.current || controller.signal.aborted) return;
      setError(
        err instanceof Error ? err.message : "Unable to load incidents.",
      );
    } finally {
      if (seq === seqRef.current) {
        setLoading(false);
      }
    }
  }, [statusFilter, severityFilter]);

  useEffect(() => {
    void load();
    return () => {
      abortRef.current?.abort();
    };
  }, [load]);

  const visibleIncidents = useMemo(() => {
    return incidents.filter((inc) => {
      const matchesStatus =
        statusFilter === "ALL" || inc.status === statusFilter;
      const matchesSeverity =
        severityFilter === "ALL" || inc.severity === severityFilter;
      const q = searchQuery.trim().toLowerCase();
      const matchesQuery =
        !q ||
        inc.id.toLowerCase().includes(q) ||
        inc.title.toLowerCase().includes(q) ||
        inc.summary.toLowerCase().includes(q) ||
        (inc.clusterId ?? "").toLowerCase().includes(q) ||
        (inc.component ?? "").toLowerCase().includes(q) ||
        (inc.assignee ?? "").toLowerCase().includes(q);
      return matchesStatus && matchesSeverity && matchesQuery;
    });
  }, [incidents, statusFilter, severityFilter, searchQuery]);

  const selectedIncident = useMemo(
    () => incidents.find((item) => item.id === selectedId) ?? null,
    [incidents, selectedId],
  );

  const handleUpdate = async (
    incidentId: string,
    payload: { status?: IncidentStatus; assignee?: string; note?: string },
  ) => {
    setError(null);
    try {
      const token = operatorStore.getState().accessToken;
      const updated = await incidentsService.updateIncident(
        incidentId,
        payload,
        token,
      );
      setIncidents((prev) =>
        prev.map((item) => (item.id === incidentId ? updated : item)),
      );
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to update incident.",
      );
      throw err;
    }
  };

  const handleResolve = async (incidentId: string, note?: string) => {
    setError(null);
    try {
      const token = operatorStore.getState().accessToken;
      const updated = await incidentsService.resolveIncident(
        incidentId,
        note,
        token,
      );
      setIncidents((prev) =>
        prev.map((item) => (item.id === incidentId ? updated : item)),
      );
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to resolve incident.",
      );
      throw err;
    }
  };

  return (
    <div className="operator-page">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="operator-title">Incidents</h1>
          <p className="operator-subtitle">
            Triage cluster faults, GPU ECC errors, scheduling stalls, and service alerts.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <input
            type="search"
            aria-label="Search incidents"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search ID, title, cluster…"
            className="w-52 rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          />
          <select
            aria-label="Filter incidents by severity"
            value={severityFilter}
            onChange={(e) =>
              setSeverityFilter(e.target.value as IncidentSeverity | "ALL")
            }
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All severities</option>
            <option value="CRITICAL">CRITICAL</option>
            <option value="HIGH">HIGH</option>
            <option value="MEDIUM">MEDIUM</option>
            <option value="LOW">LOW</option>
          </select>
          <select
            aria-label="Filter incidents by status"
            value={statusFilter}
            onChange={(e) =>
              setStatusFilter(e.target.value as IncidentStatus | "ALL")
            }
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900"
          >
            <option value="ALL">All statuses</option>
            <option value="OPEN">OPEN</option>
            <option value="INVESTIGATING">INVESTIGATING</option>
            <option value="MITIGATED">MITIGATED</option>
            <option value="RESOLVED">RESOLVED</option>
          </select>
          <button
            type="button"
            onClick={() => void load()}
            className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Refresh
          </button>
        </div>
      </div>

      {error && <ErrorState message={error} onRetry={() => void load()} />}

      {loading ? (
        <Loading label="Loading incidents…" rows={4} />
      ) : (
        <IncidentTable
          incidents={visibleIncidents}
          selectedIncidentId={selectedId}
          onSelectIncident={(inc) => setSelectedId(inc.id)}
          onResolveIncident={(inc) => void handleResolve(inc.id)}
        />
      )}

      {selectedIncident && (
        <IncidentDetails
          incident={selectedIncident}
          onUpdate={handleUpdate}
          onResolve={handleResolve}
          onClose={() => setSelectedId(null)}
        />
      )}
    </div>
  );
}