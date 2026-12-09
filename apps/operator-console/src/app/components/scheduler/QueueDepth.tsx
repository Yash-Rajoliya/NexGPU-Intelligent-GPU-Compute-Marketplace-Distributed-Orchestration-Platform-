import type { QueueBucketMetric } from "../../types/scheduler";

export function QueueDepth({ buckets }: { buckets: QueueBucketMetric[] }) {
  const totalQueued = buckets.reduce((sum, b) => sum + Math.max(0, b.queuedCount), 0);
  const maxCount = Math.max(1, ...buckets.map((b) => Math.max(0, b.queuedCount)));

  return (
    <section className="rounded-xl border border-slate-200 bg-white p-5">
      <div className="mb-4 flex items-center justify-between gap-2">
        <div>
          <h2 className="text-base font-semibold text-slate-900">
            Scheduler queue depth
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Pending GPU allocation requests by priority tier and accelerator model.
          </p>
        </div>
        <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold tabular-nums text-slate-800">
          {totalQueued} queued
        </span>
      </div>

      {!buckets.length ? (
        <div className="rounded-lg border border-dashed border-slate-200 py-8 text-center text-sm text-slate-500">
          No queued workloads waiting for scheduling.
        </div>
      ) : (
        <div className="space-y-3">
          {buckets.map((bucket, idx) => {
            const widthPct = Math.max(
              4,
              Math.min(100, Math.round((bucket.queuedCount / maxCount) * 100)),
            );
            return (
              <div key={`${bucket.priority}-${bucket.gpuModel}-${idx}`} className="space-y-1">
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                  <span className="font-medium text-slate-900">
                    [{bucket.priority}] {bucket.gpuModel}
                  </span>
                  <span className="tabular-nums text-slate-600">
                    {bucket.queuedCount} jobs ({bucket.requestedGpus} GPUs) • oldest wait{" "}
                    {bucket.oldestWaitSeconds}s
                  </span>
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full rounded-full bg-indigo-600"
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