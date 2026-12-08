import { useEffect, useState } from "react";
import { useApi } from "../../providers";

type Auction = {
  id: string;
  status: string;
  startsAt?: string;
  endsAt?: string;
  region?: string;
};

export function AuctionStatus() {
  const api = useApi();
  const [items, setItems] = useState<Auction[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: Auction[] }>("/v1/marketplace/auctions")
      .then((result) => active && setItems(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Auction status unavailable"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="rounded-xl border bg-white p-5">
      <h2 className="font-semibold">Auction status</h2>
      {error && <p className="mt-3 text-sm text-slate-500">{error}</p>}
      <div className="mt-3 grid gap-3 md:grid-cols-2">
        {items.map((auction) => (
          <article key={auction.id} className="rounded-lg border p-3">
            <p className="font-medium">{auction.region || "Marketplace auction"}</p>
            <p className="mt-1 text-sm text-slate-600">Status: {auction.status}</p>
            <p className="mt-1 text-xs text-slate-500">
              {auction.startsAt ? new Date(auction.startsAt).toLocaleString() : "Start time unavailable"}
              {" — "}
              {auction.endsAt ? new Date(auction.endsAt).toLocaleString() : "End time unavailable"}
            </p>
          </article>
        ))}
        {!items.length && !error && <p className="text-sm text-slate-500">No active auctions found.</p>}
      </div>
    </section>
  );
}