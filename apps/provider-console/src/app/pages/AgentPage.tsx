import { useCallback, useEffect, useRef, useState } from "react";
import * as clustersService from "../services/clusters";
import { providerStore } from "../store/providerStore";
import { StatusBadge } from "../components/common/StatusBadge";
import { ErrorState } from "../components/common/ErrorState";

export function AgentPage() {
  const [agentVersion] = useState("dgcm-provider-agent/v1.4.2");
  const [heartbeatIntervalSec, setHeartbeatIntervalSec] = useState<number>(
    () => providerStore.getState().heartbeatIntervalSec,
  );
  const [lastHeartbeat, setLastHeartbeat] = useState<string | null>(
    () => providerStore.getState().lastSyncedAt,
  );
  const [restarting, setRestarting] = useState(false);
  const [syncing, setSyncing] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const timerRef = useRef<number | null>(null);

  const sendTelemetryHeartbeat = useCallback(async () => {
    setSyncing(true);
    setError(null);
    try {
      const token = providerStore.getState().session?.accessToken;
      const clusters = await clustersService.listClusters(undefined, token);
      if (clusters.length > 0) {
        await clustersService.syncClusterHeartbeat(clusters[0].id, token);
      }
      const now = new Date().toISOString();
      setLastHeartbeat(now);
      providerStore.markSynced(now);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Failed to push provider agent heartbeat.",
      );
    } finally {
      setSyncing(false);
    }
  }, []);

  useEffect(() => {
    providerStore.setHeartbeatIntervalSec(heartbeatIntervalSec);
    if (timerRef.current) {
      window.clearInterval(timerRef.current);
    }
    timerRef.current = window.setInterval(() => {
      void sendTelemetryHeartbeat();
    }, heartbeatIntervalSec * 1000);

    return () => {
      if (timerRef.current) {
        window.clearInterval(timerRef.current);
      }
    };
  }, [heartbeatIntervalSec, sendTelemetryHeartbeat]);

  const handleRestartAgent = async () => {
    setRestarting(true);
    setError(null);
    try {
      await sendTelemetryHeartbeat();
    } finally {
      setRestarting(false);
    }
  };

  return (
    <div className="space-y-6 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
            Provider agent
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Monitor daemon connectivity, capacity heartbeat cadence, and NVML/GPU discovery status.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <StatusBadge
            status={
              restarting || syncing ? "RECONNECTING" : error ? "DEGRADED" : "CONNECTED"
            }
          />
          <button
            type="button"
            onClick={() => void sendTelemetryHeartbeat()}
            disabled={syncing || restarting}
            className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-60"
          >
            {syncing ? "Syncing…" : "Send heartbeat now"}
          </button>
          <button
            type="button"
            onClick={() => void handleRestartAgent()}
            disabled={restarting || syncing}
            className="rounded-lg bg-slate-900 px-3 py-1.5 text-xs font-medium text-white hover:bg-slate-800 disabled:opacity-60"
          >
            {restarting ? "Restarting…" : "Reload agent config"}
          </button>
        </div>
      </div>

      {error && (
        <ErrorState
          title="Telemetry heartbeat error"
          message={error}
          onRetry={() => void sendTelemetryHeartbeat()}
        />
      )}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Agent build</p>
          <p className="mt-1 font-mono text-sm font-semibold text-slate-900">
            {agentVersion}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Heartbeat interval</p>
          <p className="mt-1 text-sm font-semibold tabular-nums text-slate-900">
            Every {heartbeatIntervalSec}s
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Last telemetry sync</p>
          <p className="mt-1 font-mono text-xs font-medium text-slate-900">
            {lastHeartbeat ?? "Pending sync"}
          </p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-xs text-slate-500">Control-plane stream</p>
          <p className="mt-1 text-sm font-semibold text-emerald-700">
            gRPC / TLS active
          </p>
        </div>
      </div>

      <div className="rounded-xl border border-slate-200 bg-white p-5">
        <h2 className="text-base font-semibold text-slate-900">
          Heartbeat cadence
        </h2>
        <p className="mt-1 text-sm text-slate-500">
          Lower intervals detect GPU faults faster at the cost of higher control-plane ingestion rate.
        </p>
        <div className="mt-4 flex flex-wrap gap-2">
          {[5, 10, 15, 30].map((sec) => (
            <button
              key={sec}
              type="button"
              onClick={() => setHeartbeatIntervalSec(sec)}
              className={`rounded-lg border px-3 py-1.5 text-xs font-medium ${
                heartbeatIntervalSec === sec
                  ? "border-slate-900 bg-slate-900 text-white"
                  : "border-slate-300 bg-white text-slate-700 hover:bg-slate-50"
              }`}
            >
              {sec}s interval
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}