export type CostBreakdownItem = {
  id: string;
  label: string;
  category: "compute" | "storage" | "network" | "checkpoint";
  gpuModel?: string;
  gpuHours: number;
  amountUsd: number;
};

const categoryStyles: Record<CostBreakdownItem["category"], string> = {
  compute: "bg-slate-900",
  storage: "bg-blue-600",
  network: "bg-indigo-500",
  checkpoint: "bg-emerald-600",
};

const categoryLabels: Record<CostBreakdownItem["category"], string> = {
  compute: "GPU compute",
  storage: "Checkpoint storage",
  network: "Cross-region transfer",
  checkpoint: "Snapshot & recovery",
};

export function CostBreakdown({
  items,
  currency = "USD",
}: {
  items: CostBreakdownItem[];
  currency?: string;
}) {
  const totalAmount = items.reduce(
    (sum, item) => sum + Math.max(0, item.amountUsd),
    0,
  );
  const totalGpuHours = items.reduce(
    (sum, item) => sum + Math.max(0, item.gpuHours),
    0,
  );

  const grouped = items.reduce<Record<string, number>>((acc, item) => {
    const key = item.category;
    acc[key] = (acc[key] ?? 0) + Math.max(0, item.amountUsd);
    return acc;
  }, {});

  return (
    <section className="rounded-xl border border-slate-200 bg-white">
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-200 p-5">
        <div>
          <h2 className="text-base font-semibold text-slate-900">Cost breakdown</h2>
          <p className="mt-1 text-sm text-slate-500">
            Itemized GPU compute, checkpoint storage, and migration transfer charges.
          </p>
        </div>
        <div className="text-right">
          <p className="text-xs uppercase tracking-wide text-slate-500">Total metered</p>
          <p className="mt-0.5 text-xl font-semibold tabular-nums text-slate-900">
            {new Intl.NumberFormat("en-US", {
              style: "currency",
              currency,
              minimumFractionDigits: 2,
              maximumFractionDigits: 4,
            }).format(totalAmount)}
          </p>
          <p className="text-xs tabular-nums text-slate-500">
            {totalGpuHours.toFixed(2)} GPU-hrs
          </p>
        </div>
      </div>

      {totalAmount > 0 && (
        <div className="border-b border-slate-100 px-5 py-4">
          <div className="flex h-2.5 w-full overflow-hidden rounded-full bg-slate-100">
            {(Object.keys(categoryLabels) as CostBreakdownItem["category"][]).map(
              (cat) => {
                const amount = grouped[cat] ?? 0;
                if (amount <= 0) return null;
                const pct = Math.max(2, (amount / totalAmount) * 100);
                return (
                  <div
                    key={cat}
                    title={`${categoryLabels[cat]}: $${amount.toFixed(2)}`}
                    className={`${categoryStyles[cat]} h-full transition-all`}
                    style={{ width: `${pct}%` }}
                  />
                );
              },
            )}
          </div>
          <div className="mt-3 flex flex-wrap gap-4 text-xs text-slate-600">
            {(Object.keys(categoryLabels) as CostBreakdownItem["category"][]).map(
              (cat) => {
                const amount = grouped[cat] ?? 0;
                if (amount <= 0) return null;
                const share = Math.round((amount / totalAmount) * 100);
                return (
                  <div key={cat} className="flex items-center gap-1.5">
                    <span
                      className={`inline-block h-2.5 w-2.5 rounded-full ${categoryStyles[cat]}`}
                    />
                    <span>{categoryLabels[cat]}</span>
                    <span className="font-medium tabular-nums text-slate-900">
                      ({share}%)
                    </span>
                  </div>
                );
              },
            )}
          </div>
        </div>
      )}

      <div className="overflow-x-auto">
        <table className="w-full min-w-[640px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-600">
            <tr>
              {["Line item", "Category", "Accelerator", "GPU-hours", "Share", "Amount"].map(
                (header) => (
                  <th key={header} className="px-4 py-3 font-medium">
                    {header}
                  </th>
                ),
              )}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200">
            {items.map((item) => {
              const sharePct =
                totalAmount > 0 ? ((item.amountUsd / totalAmount) * 100).toFixed(1) : "0.0";
              return (
                <tr key={item.id}>
                  <td className="px-4 py-3 font-medium text-slate-900">{item.label}</td>
                  <td className="px-4 py-3 text-slate-600">
                    {categoryLabels[item.category]}
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-700">
                    {item.gpuModel || "—"}
                  </td>
                  <td className="px-4 py-3 tabular-nums text-slate-700">
                    {item.gpuHours.toFixed(2)}
                  </td>
                  <td className="px-4 py-3 tabular-nums text-slate-600">{sharePct}%</td>
                  <td className="px-4 py-3 font-medium tabular-nums text-slate-900">
                    ${item.amountUsd.toFixed(4)}
                  </td>
                </tr>
              );
            })}
            {!items.length && (
              <tr>
                <td colSpan={6} className="px-4 py-8 text-center text-slate-500">
                  No metered billing items recorded for this period.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}