import type { Bid, CreateBidRequest, MarketListing } from "../types/marketplace";
import { apiRequest } from "./api";

export function listListings(
  token?: string | null,
  signal?: AbortSignal,
): Promise<MarketListing[]> {
  return apiRequest<MarketListing[]>("/v1/marketplace/listings", {
    token,
    signal,
    dedupeKey: `GET:/v1/marketplace/listings:${token ?? ""}`,
  });
}

export function listMyBids(
  token?: string | null,
  signal?: AbortSignal,
): Promise<Bid[]> {
  return apiRequest<Bid[]>("/v1/marketplace/bids", {
    token,
    signal,
    dedupeKey: `GET:/v1/marketplace/bids:${token ?? ""}`,
  });
}

export function placeBid(
  request: CreateBidRequest,
  token?: string | null,
  signal?: AbortSignal,
): Promise<Bid> {
  return apiRequest<Bid>("/v1/marketplace/bids", {
    method: "POST",
    token,
    body: request,
    signal,
  });
}

export function cancelBid(
  id: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<void> {
  return apiRequest<void>(`/v1/marketplace/bids/${encodeURIComponent(id)}`, {
    method: "DELETE",
    token,
    signal,
  });
}