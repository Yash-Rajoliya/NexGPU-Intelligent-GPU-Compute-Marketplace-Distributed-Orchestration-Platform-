import type { Bid, CreateBidRequest, MarketListing } from "../types/marketplace";
import { apiRequest } from "./api";

export function listListings(): Promise<MarketListing[]> {
  return apiRequest<MarketListing[]>("/v1/marketplace/listings");
}

export function listMyBids(): Promise<Bid[]> {
  return apiRequest<Bid[]>("/v1/marketplace/bids");
}

export function placeBid(request: CreateBidRequest): Promise<Bid> {
  return apiRequest<Bid>("/v1/marketplace/bids", {
    method: "POST",
    body: request,
  });
}

export function cancelBid(id: string): Promise<void> {
  return apiRequest<void>(`/v1/marketplace/bids/${encodeURIComponent(id)}`, {
    method: "DELETE",
  });
}