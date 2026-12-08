export type MigrationJob = {
  migrationId: string;
  workloadId: string;
  checkpointId: string;
  sourceCluster: string;
  targetCluster: string;
  phase:
    | "QUIESCING"
    | "TRANSFERRING_SNAPSHOT"
    | "RESTORING_STATE"
    | "COMPLETED"
    | "FAILED";
  progressPercent: number;
  bytesTransferredGiB: number;
  totalBytesGiB: number;
  etaSeconds?: number;
};

const phaseSteps: MigrationJob["phase"][] = [
  "QUIESCING",
  "TRANSFERRING_SNAPSHOT",
  "RESTORING_STATE",
  "COMPLETED",
];

const phaseLabels: Record<MigrationJob["phase"], string> = {
  QUIESCING: "Quiescing source GPUs",
  TRANSFERRING_SNAPSHOT: "Transferring checkpoint",
  RESTORING_STATE: "Restoring target runtime",
  COMPLETED: "Migration completed",
  FAILED: "Migration failed",
};

export function MigrationProgress({
  migrations,
}: {
  migrations: MigrationJob[];
}) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Live checkpoint migrations
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Cross-node and cross-cluster workload failover progress from verified snapshots.
          </p>
        </div>
        <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium tabular-nums text-slate-700">
          {migrations.length} {migrations.length === 1 ? "migration" : "migrations"}
        </span>
      </div>

      {!migrations.length ? (
        <div className="rounded-lg border border-dashed border-slate-200 px-4 py-8 text-center text-sm text-slate-500">
          No active or recent checkpoint migrations.
        </div>
      ) : (
        <div className="space-y-4">
          {migrations.map((job) => {
            const pct = Math.max(0, Math.min(100, Math.round(job.progressPercent)));
            const isFailed = job.phase === "FAILED";
            const activeStepIndex = phaseSteps.indexOf(job.phase);

            return (
              <article
                key={job.migrationId}
                className="rounded-xl border border-slate-200 bg-slate-50/50 p-4"
              >
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div className="min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="font-mono text-xs font-semibold text-slate-900">
                        {job.migrationId}
                      </span>
                      <span className="text-xs text-slate-400">•</span>
                      <span className="font-mono text-xs text-slate-600">
                        Workload {job.workloadId}
                      </span>
                    </div>
                    <p className="mt-1 text-sm text-slate-700">
                      <span className="font-medium">{job.sourceCluster}</span>
                      <span className="mx-2 text-slate-400">→</span>
                      <span className="font-medium">{job.targetCluster}</span>
                    </p>
                  </div>

                  <div className="text-right">
                    <span
                      className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium ${
                        isFailed
                          ? "bg-red-100 text-red-700"
                          : job.phase === "COMPLETED"
                            ? "bg-emerald-100 text-emerald-700"
                            : "bg-blue-100 text-blue-700"
                      }`}
                    >
                      {phaseLabels[job.phase]}
                    </span>
                    <p className="mt-1 text-xs tabular-nums text-slate-500">
                      {job.bytesTransferredGiB.toFixed(2)} / {job.totalBytesGiB.toFixed(2)} GiB
                      {typeof job.etaSeconds === "number" &&
                        job.phase !== "COMPLETED" &&
                        !isFailed &&
                        ` • ETA ${job.etaSeconds}s`}
                    </p>
                  </div>
                </div>

                <div className="mt-3">
                  <div className="mb-1 flex items-center justify-between text-xs text-slate-600">
                    <span>Snapshot {job.checkpointId}</span>
                    <span className="font-semibold tabular-nums text-slate-900">{pct}%</span>
                  </div>
                  <div className="h-2 w-full overflow-hidden rounded-full bg-slate-200">
                    <div
                      className={`h-full rounded-full transition-all ${
                        isFailed
                          ? "bg-red-600"
                          : job.phase === "COMPLETED"
                            ? "bg-emerald-600"
                            : "bg-blue-600"
                      }`}
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                </div>

                <ol className="mt-3 grid grid-cols-2 gap-2 text-xs sm:grid-cols-4">
                  {phaseSteps.map((step, idx) => {
                    const done = !isFailed && activeStepIndex >= idx;
                    return (
                      <li
                        key={step}
                        className={`rounded-md border px-2.5 py-1.5 text-center ${
                          done
                            ? "border-slate-300 bg-white font-medium text-slate-900"
                            : "border-transparent bg-slate-100/70 text-slate-400"
                        }`}
                      >
                        {phaseLabels[step]}
                      </li>
                    );
                  })}
                </ol>
              </article>
            );
          })}
        </div>
      )}
    </section>
  );
}