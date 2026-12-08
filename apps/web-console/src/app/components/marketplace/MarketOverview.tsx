type MarketData = {
  activeListings: number;
  availableGpus: number;
  averageHourlyPrice: number;
  region: string;
};

export function MarketOverview({ data }: { data: MarketData }) {
  const cards = [
    ["Active listings", data.activeListings.toLocaleString()],
    ["Available GPUs", data.availableGpus.toLocaleString()],
    ["Average hourly price", `$${data.averageHourlyPrice.toFixed(2)}`],
    ["Reporting region", data.region || "All regions"],
  ];

  return (
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      {cards.map(([label, value]) => (
        <article key={label} className="rounded-xl border bg-white p-5">
          <p className="text-sm text-slate-500">{label}</p>
          <p className="mt-3 text-2xl font-semibold text-slate-900">{value}</p>
        </article>
      ))}
    </div>
  );
}