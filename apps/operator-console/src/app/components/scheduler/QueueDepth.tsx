import type { QueueBucketMetric } from "../../types/scheduler";

export function QueueDepth({ buckets }: { buckets: QueueBucketMetric[] }) {
  const totalQueued = buckets.reduce(
    (sum, b) => sum + (Number.isFinite(b.queuedCount) ? Math.max(0, b.queuedCount) : 0),
    0,
  );
  const totalRequestedGpus = buckets.reduce(
    (sum, b) =>
      sum + (Number.isFinite(b.requestedGpus) ? Math.max(0, b.requestedGpus) : 0),
    0,
  );
  const maxCount = Math.max(
    1,
    ...buckets.map((b) =>
      Number.isFinite(b.queuedCount) ? Math.max(0, b.queuedCount) : 0,
    ),
  );

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Scheduler queue depth
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Pending GPU allocation requests by priority tier and accelerator model.
          </p>
        </div>
        <div className="flex items-center gap-2 text-xs">
          <span className="rounded-full bg-slate-100 px-3 py-1 font-semibold tabular-nums text-slate-800">
            {totalQueued} queued
          </span>
          <span className="rounded-full bg-blue-50 px-3 py-1 font-semibold tabular-nums text-blue-800">
            {totalRequestedGpus} GPUs requested
          </span>
        </div>
      </div>

      {!buckets.length ? (
        <div className="rounded-lg border border-dashed border-slate-200 py-8 text-center text-sm text-slate-500">
          No queued workloads waiting for scheduling.
        </div>
      ) : (
        <div className="space-y-3">
          {buckets.map((bucket, idx) => {
            const count = Number.isFinite(bucket.queuedCount)
              ? Math.max(0, bucket.queuedCount)
              : 0;
            const gpus = Number.isFinite(bucket.requestedGpus)
              ? Math.max(0, bucket.requestedGpus)
              : 0;
            const waitSec = Number.isFinite(bucket.oldestWaitSeconds)
              ? Math.max(0, bucket.oldestWaitSeconds)
              : 0;
            const widthPct =
              count > 0
                ? Math.max(6, Math.min(100, Math.round((count / maxCount) * 100)))
                : 0;

            return (
              <div
                key={`${bucket.priority}-${bucket.gpuModel}-${idx}`}
                className="space-y-1"
              >
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                  <span className="font-medium text-slate-900">
                    [{bucket.priority}] {bucket.gpuModel}
                  </span>
                  <span className="tabular-nums text-slate-600">
                    {count} {count === 1 ? "job" : "jobs"} ({gpus} GPUs) • oldest
                    wait {waitSec}s
                  </span>
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full rounded-full bg-indigo-600 transition-all"
                    style={{ width: `${widthPct}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}