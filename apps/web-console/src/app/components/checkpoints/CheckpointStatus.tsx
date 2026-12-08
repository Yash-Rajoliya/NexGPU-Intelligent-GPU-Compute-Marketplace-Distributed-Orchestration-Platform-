export type CheckpointRecord = {
  id: string;
  workloadId: string;
  sequence: number;
  step: number;
  sizeGiB: number;
  checksum: string;
  status: "VERIFIED" | "SAVING" | "CORRUPTED" | "RESTORING";
  createdAt: string;
  restoreSeconds?: number;
};

const statusBadgeStyles: Record<CheckpointRecord["status"], string> = {
  VERIFIED: "bg-emerald-50 text-emerald-700 border-emerald-200",
  SAVING: "bg-blue-50 text-blue-700 border-blue-200",
  RESTORING: "bg-amber-50 text-amber-700 border-amber-200",
  CORRUPTED: "bg-red-50 text-red-700 border-red-200",
};

export function CheckpointStatus({
  checkpoints,
  onRestore,
}: {
  checkpoints: CheckpointRecord[];
  onRestore?: (checkpoint: CheckpointRecord) => void;
}) {
  const verifiedCount = checkpoints.filter((c) => c.status === "VERIFIED").length;
  const totalStorageGiB = checkpoints.reduce(
    (sum, c) => sum + Math.max(0, c.sizeGiB),
    0,
  );
  const latestVerified = [...checkpoints]
    .filter((c) => c.status === "VERIFIED")
    .sort((a, b) => b.sequence - a.sequence)[0];

  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-200 p-5">
        <div>
          <h2 className="text-base font-semibold text-slate-900">Checkpoint status</h2>
          <p className="mt-1 text-sm text-slate-500">
            SHA-256 verified training snapshots available for preemption and node failover recovery.
          </p>
        </div>
        <div className="flex flex-wrap gap-4 text-sm">
          <div className="rounded-lg bg-slate-50 px-3 py-2">
            <span className="text-slate-500">Verified: </span>
            <span className="font-semibold tabular-nums text-slate-900">
              {verifiedCount} / {checkpoints.length}
            </span>
          </div>
          <div className="rounded-lg bg-slate-50 px-3 py-2">
            <span className="text-slate-500">Snapshot footprint: </span>
            <span className="font-semibold tabular-nums text-slate-900">
              {totalStorageGiB.toFixed(2)} GiB
            </span>
          </div>
          {latestVerified && (
            <div className="rounded-lg bg-emerald-50 px-3 py-2 text-emerald-800">
              <span>Latest safe step: </span>
              <span className="font-mono font-semibold">#{latestVerified.step}</span>
            </div>
          )}
        </div>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full min-w-[760px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {[
                "Checkpoint ID",
                "Workload",
                "Step / Seq",
                "Size",
                "Checksum",
                "Status",
                "Actions",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {checkpoints.map((ckpt) => (
              <tr key={ckpt.id}>
                <td className="px-4 py-3 font-mono text-xs text-slate-900">
                  {ckpt.id}
                </td>
                <td className="px-4 py-3 font-mono text-xs text-slate-700">
                  {ckpt.workloadId}
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  Step {ckpt.step.toLocaleString()} (seq {ckpt.sequence})
                </td>
                <td className="px-4 py-3 tabular-nums text-slate-700">
                  {ckpt.sizeGiB.toFixed(2)} GiB
                </td>
                <td
                  title={ckpt.checksum}
                  className="px-4 py-3 font-mono text-xs text-slate-500"
                >
                  {ckpt.checksum.slice(0, 12)}…
                </td>
                <td className="px-4 py-3">
                  <span
                    className={`inline-flex rounded-full border px-2.5 py-0.5 text-xs font-medium ${statusBadgeStyles[ckpt.status]}`}
                  >
                    {ckpt.status}
                  </span>
                </td>
                <td className="px-4 py-3">
                  {onRestore && ckpt.status === "VERIFIED" ? (
                    <button
                      type="button"
                      onClick={() => onRestore(ckpt)}
                      className="rounded-lg border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 transition hover:bg-slate-100"
                    >
                      Restore
                    </button>
                  ) : (
                    <span className="text-xs text-slate-400">
                      {ckpt.restoreSeconds ? `~${ckpt.restoreSeconds.toFixed(1)}s` : "—"}
                    </span>
                  )}
                </td>
              </tr>
            ))}
            {!checkpoints.length && (
              <tr>
                <td colSpan={7} className="px-4 py-8 text-center text-slate-500">
                  No checkpoints recorded yet.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}