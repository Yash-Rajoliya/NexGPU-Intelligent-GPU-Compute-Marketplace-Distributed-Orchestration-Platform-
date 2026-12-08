import { useCallback, useEffect, useState } from "react";
import type { MarketListing, Bid, CreateBidRequest } from "../types/marketplace";
import * as marketplaceApi from "../services/marketplace";

export function useMarketplace() {
  const [listings, setListings] = useState<MarketListing[]>([]);
  const [bids, setBids] = useState<Bid[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [nextListings, nextBids] = await Promise.all([
        marketplaceApi.listListings(),
        marketplaceApi.listMyBids(),
      ]);
      setListings(nextListings);
      setBids(nextBids);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load marketplace data.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  const placeBid = useCallback(async (request: CreateBidRequest) => {
    const bid = await marketplaceApi.placeBid(request);
    setBids((current) => [bid, ...current]);
    return bid;
  }, []);

  return { listings, bids, loading, error, refresh, placeBid };
}