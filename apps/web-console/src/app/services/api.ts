export type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

export interface RequestOptions {
  method?: HttpMethod;
  token?: string | null;
  body?: unknown;
  headers?: Record<string, string>;
  signal?: AbortSignal;
  timeoutMs?: number;
  dedupeKey?: string;
}

export interface SessionExpiredHandler {
  onUnauthorized?: (error: ApiError) => void;
}

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? "").replace(/\/+$/, "");
const DEFAULT_TIMEOUT_MS = 15000;

let unauthorizedHandler: SessionExpiredHandler["onUnauthorized"];
const inflightRequests = new Map<string, Promise<unknown>>();

export function setUnauthorizedHandler(
  handler?: SessionExpiredHandler["onUnauthorized"],
): void {
  unauthorizedHandler = handler;
}

export class ApiError extends Error {
  public readonly isUnauthorized: boolean;
  public readonly isRetryable: boolean;

  constructor(
    message: string,
    public readonly status: number,
    public readonly code?: string,
    public readonly details?: Record<string, unknown>,
  ) {
    super(message);
    this.name = status === 401 ? "UnauthorizedError" : "ApiError";
    this.isUnauthorized = status === 401;
    this.isRetryable = status === 408 || status === 429 || status >= 500;
  }
}

function createTimeoutSignal(
  externalSignal: AbortSignal | undefined,
  timeoutMs: number,
): { signal: AbortSignal; cleanup: () => void } {
  const controller = new AbortController();
  const timer = window.setTimeout(() => {
    controller.abort(new DOMException("Request timed out.", "TimeoutError"));
  }, timeoutMs);

  const onAbort = () => {
    controller.abort(externalSignal?.reason ?? new DOMException("Request aborted.", "AbortError"));
  };

  if (externalSignal) {
    if (externalSignal.aborted) {
      onAbort();
    } else {
      externalSignal.addEventListener("abort", onAbort, { once: true });
    }
  }

  return {
    signal: controller.signal,
    cleanup: () => {
      window.clearTimeout(timer);
      externalSignal?.removeEventListener("abort", onAbort);
    },
  };
}

export async function apiRequest<T>(
  path: string,
  options: RequestOptions = {},
): Promise<T> {
  if (!path.startsWith("/") || path.startsWith("//")) {
    throw new Error("API paths must be absolute paths on the configured API origin.");
  }

  const method: HttpMethod = options.method ?? "GET";
  const dedupeKey =
    options.dedupeKey ??
    (method === "GET" ? `GET:${API_BASE_URL}${path}:${options.token ?? ""}` : undefined);

  if (dedupeKey && inflightRequests.has(dedupeKey)) {
    return inflightRequests.get(dedupeKey) as Promise<T>;
  }

  const execute = async (): Promise<T> => {
    const { signal, cleanup } = createTimeoutSignal(
      options.signal,
      options.timeoutMs ?? DEFAULT_TIMEOUT_MS,
    );

    try {
      const headers: Record<string, string> = {
        Accept: "application/json",
        ...options.headers,
      };

      if (options.body !== undefined && !("Content-Type" in headers)) {
        headers["Content-Type"] = "application/json";
      }
      if (options.token) {
        headers.Authorization = `Bearer ${options.token}`;
      }

      let response: Response;
      try {
        response = await fetch(`${API_BASE_URL}${path}`, {
          method,
          headers,
          body: options.body === undefined ? undefined : JSON.stringify(options.body),
          signal,
          credentials: "same-origin",
        });
      } catch (err) {
        if (err instanceof DOMException && err.name === "TimeoutError") {
          throw new ApiError("The request timed out. Please try again.", 408, "REQUEST_TIMEOUT");
        }
        if (err instanceof DOMException && err.name === "AbortError") {
          throw new ApiError("The request was cancelled.", 499, "REQUEST_CANCELLED");
        }
        throw new ApiError(
          err instanceof Error ? err.message : "Network error while contacting the API.",
          0,
          "NETWORK_ERROR",
        );
      }

      if (!response.ok) {
        let message = `Request failed with status ${response.status}.`;
        let code: string | undefined;
        let details: Record<string, unknown> | undefined;

        try {
          const payload = (await response.json()) as {
            message?: string;
            error?: string | { message?: string; code?: string };
            code?: string;
            details?: Record<string, unknown>;
          };

          if (typeof payload.message === "string" && payload.message.trim()) {
            message = payload.message.trim();
          } else if (typeof payload.error === "string" && payload.error.trim()) {
            message = payload.error.trim();
          } else if (
            payload.error &&
            typeof payload.error === "object" &&
            typeof payload.error.message === "string" &&
            payload.error.message.trim()
          ) {
            message = payload.error.message.trim();
          }

          code =
            payload.code ??
            (payload.error && typeof payload.error === "object"
              ? payload.error.code
              : undefined);
          details = payload.details;
        } catch {
          // Non-JSON error response body.
        }

        const apiError = new ApiError(message, response.status, code, details);
        if (apiError.isUnauthorized && unauthorizedHandler) {
          unauthorizedHandler(apiError);
        }
        throw apiError;
      }

      if (response.status === 204) {
        return undefined as T;
      }

      const contentType = response.headers.get("content-type") ?? "";
      if (!contentType.toLowerCase().includes("application/json")) {
        throw new ApiError(
          "The API returned an unexpected non-JSON response format.",
          response.status,
          "INVALID_CONTENT_TYPE",
        );
      }

      return (await response.json()) as Promise<T>;
    } finally {
      cleanup();
    }
  };

  const promise = execute();
  if (dedupeKey) {
    inflightRequests.set(dedupeKey, promise);
    promise.finally(() => {
      if (inflightRequests.get(dedupeKey) === promise) {
        inflightRequests.delete(dedupeKey);
      }
    });
  }

  return promise;
}