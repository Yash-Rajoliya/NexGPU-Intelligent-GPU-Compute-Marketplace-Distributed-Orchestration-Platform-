import { useEffect, useState } from "react";
import { MarketOverview } from "../components/marketplace/MarketOverview";
import { PriceChart } from "../components/marketplace/PriceChart";
import { useApi } from "../providers";

type MarketData = {
  activeListings: number;
  availableGpus: number;
  averageHourlyPrice: number;
  region: string;
  priceHistory: Array<{ timestamp: string; price: number }>;
};

export function MarketplacePage() {
  const api = useApi();
  const [data, setData] = useState<MarketData | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<MarketData>("/v1/marketplace/overview")
      .then((result) => active && setData(result))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load marketplace"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">GPU Marketplace</h1>
        <p className="mt-1 text-sm text-slate-500">Discover available GPU compute capacity and pricing.</p>
      </header>
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      {!data ? <p role="status">Loading marketplace…</p> : (
        <>
          <MarketOverview data={data} />
          <PriceChart data={data.priceHistory} />
        </>
      )}
    </section>
  );
}