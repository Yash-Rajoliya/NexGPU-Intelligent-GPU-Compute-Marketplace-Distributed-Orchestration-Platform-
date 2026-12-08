export interface PriceHistoryEntry {
  id: string;
  gpuModel: string;
  region: string;
  previousPriceUsd: number;
  newPriceUsd: number;
  changedAt: string;
  changedBy: string;
  reason?: string;
}

export function PriceHistory({
  entries,
}: {
  entries: PriceHistoryEntry[];
}) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="border-b border-slate-200 p-5">
        <h2 className="text-base font-semibold text-slate-900">
          Rate change history
        </h2>
        <p className="mt-1 text-sm text-slate-500">
          Audit log of hourly spot offer adjustments and floor revisions across regions.
        </p>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full min-w-[700px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {[
                "GPU Model",
                "Region",
                "Previous",
                "Updated",
                "Delta",
                "Changed by",
                "Timestamp",
              ].map((header) => (
                <th key={header} className="px-4 py-3 font-medium">
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {entries.map((entry) => {
              const delta = entry.newPriceUsd - entry.previousPriceUsd;
              const deltaPct =
                entry.previousPriceUsd > 0
                  ? ((delta / entry.previousPriceUsd) * 100).toFixed(1)
                  : "0.0";
              const isIncrease = delta > 0;
              const isDecrease = delta < 0;

              return (
                <tr key={entry.id}>
                  <td className="px-4 py-3 font-medium text-slate-900">
                    {entry.gpuModel}
                  </td>
                  <td className="px-4 py-3 text-slate-600">{entry.region}</td>
                  <td className="px-4 py-3 tabular-nums text-slate-600">
                    ${entry.previousPriceUsd.toFixed(2)}/hr
                  </td>
                  <td className="px-4 py-3 font-semibold tabular-nums text-slate-900">
                    ${entry.newPriceUsd.toFixed(2)}/hr
                  </td>
                  <td className="px-4 py-3 tabular-nums">
                    <span
                      className={`inline-flex rounded-full px-2 py-0.5 text-xs font-medium ${
                        isIncrease
                          ? "bg-emerald-50 text-emerald-700"
                          : isDecrease
                            ? "bg-amber-50 text-amber-700"
                            : "bg-slate-100 text-slate-600"
                      }`}
                    >
                      {delta >= 0 ? "+" : ""}${delta.toFixed(2)} ({delta >= 0 ? "+" : ""}
                      {deltaPct}%)
                    </span>
                  </td>
                  <td className="px-4 py-3 text-slate-700">
                    <p>{entry.changedBy}</p>
                    {entry.reason && (
                      <p className="text-xs text-slate-500">{entry.reason}</p>
                    )}
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-500">
                    {entry.changedAt}
                  </td>
                </tr>
              );
            })}
            {!entries.length && (
              <tr>
                <td
                  colSpan={7}
                  className="px-4 py-8 text-center text-slate-500"
                >
                  No rate changes recorded yet.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}