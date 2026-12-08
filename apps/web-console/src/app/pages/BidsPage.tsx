import { useCallback, useEffect, useState } from "react";
import { BidForm } from "../components/marketplace/BidForm";
import { BidTable, type BidRow } from "../components/marketplace/BidTable";
import { AuctionStatus } from "../components/marketplace/AuctionStatus";
import { useApi } from "../providers";

export function BidsPage() {
  const api = useApi();
  const [bids, setBids] = useState<BidRow[]>([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    setLoading(true);
    try {
      const result = await api<{ items: BidRow[] }>("/v1/marketplace/bids");
      setBids(result.items ?? []);
      setError("");
    } catch (e) {
      setError((e as { message?: string }).message ?? "Unable to load bids");
    } finally {
      setLoading(false);
    }
  }, [api]);

  useEffect(() => { void refresh(); }, [refresh]);

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">Bids & Auctions</h1>
        <p className="mt-1 text-sm text-slate-500">Submit bids and track auction outcomes.</p>
      </header>
      <AuctionStatus />
      <BidForm onCreated={() => void refresh()} />
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      {loading ? <p role="status">Loading bids…</p> : <BidTable items={bids} />}
    </section>
  );
}