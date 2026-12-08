import { useState } from "react";
import { StatusBadge } from "../components/common/StatusBadge";

export function AgentPage() {
  const [agentVersion] = useState("dgcm-provider-agent/v1.4.2");
  const [heartbeatIntervalSec, setHeartbeatIntervalSec] = useState(5);
  const [lastHeartbeat, setLastHeartbeat] = useState(
    new Date().toISOString(),
  );
  const [restarting, setRestarting] = useState(false);

  const handleTriggerHeartbeat = () => {
    setLastHeartbeat(new Date().toISOString());
  };

  const handleRestartAgent = async () => {
    setRestarting(true);
    await new Promise((resolve) => setTimeout(resolve, 300));
    setLastHeartbeat(new Date().toISOString());
    setRestarting(false);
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
          <StatusBadge status={restarting ? "RECONNECTING" : "CONNECTED"} />
          <button
            type="button"
            onClick={handleTriggerHeartbeat}
            className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
          >
            Send heartbeat now
          </button>
          <button
            type="button"
            onClick={handleRestartAgent}
            disabled={restarting}
            className="rounded-lg bg-slate-900 px-3 py-1.5 text-xs font-medium text-white hover:bg-slate-800 disabled:opacity-60"
          >
            {restarting ? "Restarting…" : "Reload agent config"}
          </button>
        </div>
      </div>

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
          <p className="text-xs text-slate-500">Last heartbeat</p>
          <p className="mt-1 font-mono text-xs font-medium text-slate-900">
            {lastHeartbeat}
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