export type IsoTimestamp = string;

export type EntityId = string;

export type SortDirection = "asc" | "desc";

export interface ApiErrorPayload {
  code: string;
  message: string;
  details?: Record<string, unknown>;
  timestamp?: IsoTimestamp;
}

export interface PaginatedResponse<T> {
  items: T[];
  total: number;
  page: number;
  pageSize: number;
  hasMore: boolean;
}

export interface FilterQuery {
  search?: string;
  region?: string;
  status?: string;
  sortBy?: string;
  sortDirection?: SortDirection;
  page?: number;
  pageSize?: number;
}

export interface AsyncState<T> {
  data: T | null;
  loading: boolean;
  error: string | null;
  lastUpdatedAt: IsoTimestamp | null;
}

export interface SelectOption<T extends string = string> {
  label: string;
  value: T;
  disabled?: boolean;
}