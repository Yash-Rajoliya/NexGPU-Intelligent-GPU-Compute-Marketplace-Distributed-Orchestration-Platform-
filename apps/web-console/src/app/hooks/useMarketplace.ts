import { useCallback, useEffect, useRef, useState } from "react";
import { useApp } from "../providers";
import { ApiError } from "../services/api";
import * as marketplaceApi from "../services/marketplace";
import type { Bid, CreateBidRequest, MarketListing } from "../types/marketplace";

export function useMarketplace() {
  const { accessToken, clearSession } = useApp();
  const [listings, setListings] = useState<MarketListing[]>([]);
  const [bids, setBids] = useState<Bid[]>([]);
  const [loading, setLoading] = useState<boolean>(Boolean(accessToken));
  const [error, setError] = useState<string | null>(null);
  const requestSeqRef = useRef(0);
  const abortRef = useRef<AbortController | null>(null);

  const refresh = useCallback(async () => {
    if (!accessToken) {
      abortRef.current?.abort();
      setListings([]);
      setBids([]);
      setLoading(false);
      setError(null);
      return;
    }

    abortRef.current?.abort();
    const controller = new AbortController();
    abortRef.current = controller;
    const seq = ++requestSeqRef.current;

    setLoading(true);
    setError(null);

    try {
      const [nextListings, nextBids] = await Promise.all([
        marketplaceApi.listListings(accessToken, controller.signal),
        marketplaceApi.listMyBids(accessToken, controller.signal),
      ]);
      if (seq !== requestSeqRef.current || controller.signal.aborted) return;
      setListings(nextListings);
      setBids(nextBids);
    } catch (err) {
      if (seq !== requestSeqRef.current || controller.signal.aborted) return;
      if (err instanceof ApiError && err.isUnauthorized) {
        clearSession();
        setError("Session expired while loading marketplace data.");
        return;
      }
      setError(
        err instanceof Error ? err.message : "Unable to load marketplace data.",
      );
    } finally {
      if (seq === requestSeqRef.current) {
        setLoading(false);
      }
    }
  }, [accessToken, clearSession]);

  useEffect(() => {
    void refresh();
    return () => {
      abortRef.current?.abort();
    };
  }, [refresh]);

  const placeBid = useCallback(
    async (request: CreateBidRequest) => {
      setError(null);
      try {
        const bid = await marketplaceApi.placeBid(request, accessToken);
        setBids((current) => [bid, ...current.filter((b) => b.id !== bid.id)]);
        return bid;
      } catch (err) {
        if (err instanceof ApiError && err.isUnauthorized) {
          clearSession();
        }
        const message = err instanceof Error ? err.message : "Unable to place bid.";
        setError(message);
        throw err;
      }
    },
    [accessToken, clearSession],
  );

  return { listings, bids, loading, error, refresh, placeBid };
}