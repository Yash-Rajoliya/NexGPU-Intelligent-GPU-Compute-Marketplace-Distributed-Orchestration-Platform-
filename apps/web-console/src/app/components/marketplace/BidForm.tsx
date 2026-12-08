type PricePoint = { timestamp: string; price: number };

export function PriceChart({ data }: { data: PricePoint[] }) {
  const points = data.filter((point) => Number.isFinite(point.price));
  const max = Math.max(...points.map((p) => p.price), 1);

  return (
    <section className="rounded-xl border bg-white p-5">
      <div className="mb-4">
        <h2 className="font-semibold">GPU hourly price history</h2>
        <p className="mt-1 text-sm text-slate-500">Prices returned by the marketplace API.</p>
      </div>
      {!points.length ? (
        <p className="py-10 text-center text-sm text-slate-500">No price history available.</p>
      ) : (
        <div className="space-y-3" role="img" aria-label="Horizontal bars showing recent GPU prices">
          {points.slice(-12).map((point, index) => (
            <div key={`${point.timestamp}-${index}`} className="grid grid-cols-[7rem_1fr_5rem] items-center gap-3 text-sm">
              <span className="truncate text-slate-500">{new Date(point.timestamp).toLocaleDateString()}</span>
              <div className="h-3 overflow-hidden rounded-full bg-slate-100">
                <div className="h-full rounded-full bg-blue-600" style={{ width: `${Math.max(0, Math.min(100, (point.price / max) * 100))}%` }} />
              </div>
              <span className="text-right tabular-nums">${point.price.toFixed(2)}</span>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}