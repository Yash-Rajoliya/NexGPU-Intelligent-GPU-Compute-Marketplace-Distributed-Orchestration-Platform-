export type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

export interface OperatorRequestOptions {
  method?: HttpMethod;
  token?: string | null;
  body?: unknown;
  headers?: Record<string, string>;
  signal?: AbortSignal;
  timeoutMs?: number;
  dedupeKey?: string;
}

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? "").replace(/\/+$/, "");
const DEFAULT_TIMEOUT_MS = 15000;

const inflightMap = new Map<string, Promise<unknown>>();

export class OperatorApiError extends Error {
  public readonly isRetryable: boolean;

  constructor(
    message: string,
    public readonly status: number,
    public readonly code?: string,
  ) {
    super(message);
    this.name = "OperatorApiError";
    this.isRetryable = status === 408 || status === 429 || status >= 500;
  }
}

export async function operatorApiRequest<T>(
  path: string,
  options: OperatorRequestOptions = {},
): Promise<T> {
  if (!path.startsWith("/") || path.startsWith("//")) {
    throw new Error("Operator API paths must be relative root paths.");
  }

  const method: HttpMethod = options.method ?? "GET";
  const dedupeKey =
    options.dedupeKey ??
    (method === "GET" ? `GET:${API_BASE_URL}${path}:${options.token ?? ""}` : undefined);

  if (dedupeKey && inflightMap.has(dedupeKey)) {
    return inflightMap.get(dedupeKey) as Promise<T>;
  }

  const run = async (): Promise<T> => {
    const controller = new AbortController();
    const timeout = window.setTimeout(
      () => controller.abort(new DOMException("Request timed out", "TimeoutError")),
      options.timeoutMs ?? DEFAULT_TIMEOUT_MS,
    );

    const onExternalAbort = () => {
      controller.abort(options.signal?.reason);
    };

    if (options.signal) {
      if (options.signal.aborted) {
        onExternalAbort();
      } else {
        options.signal.addEventListener("abort", onExternalAbort, { once: true });
      }
    }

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
          signal: controller.signal,
          credentials: "same-origin",
        });
      } catch (err) {
        if (err instanceof DOMException && err.name === "TimeoutError") {
          throw new OperatorApiError("Operator API request timed out.", 408, "TIMEOUT");
        }
        if (err instanceof DOMException && err.name === "AbortError") {
          throw new OperatorApiError("Operator API request aborted.", 499, "ABORTED");
        }
        throw new OperatorApiError(
          err instanceof Error ? err.message : "Network error contacting operator API.",
          0,
          "NETWORK_ERROR",
        );
      }

      if (!response.ok) {
        let message = `Operator API failed (${response.status}).`;
        let code: string | undefined;
        try {
          const body = (await response.json()) as {
            message?: string;
            error?: string | { message?: string; code?: string };
            code?: string;
          };
          if (typeof body.message === "string" && body.message.trim()) {
            message = body.message.trim();
          } else if (typeof body.error === "string" && body.error.trim()) {
            message = body.error.trim();
          } else if (body.error && typeof body.error === "object" && body.error.message) {
            message = body.error.message;
          }
          code = body.code ?? (typeof body.error === "object" ? body.error?.code : undefined);
        } catch {
          // Ignore non-JSON error body
        }
        throw new OperatorApiError(message, response.status, code);
      }

      if (response.status === 204) {
        return undefined as T;
      }

      const contentType = response.headers.get("content-type") ?? "";
      if (!contentType.toLowerCase().includes("application/json")) {
        throw new OperatorApiError(
          "Operator API returned non-JSON response.",
          response.status,
          "INVALID_CONTENT_TYPE",
        );
      }

      return (await response.json()) as Promise<T>;
    } finally {
      window.clearTimeout(timeout);
      options.signal?.removeEventListener("abort", onExternalAbort);
    }
  };

  const promise = run();
  if (dedupeKey) {
    inflightMap.set(dedupeKey, promise);
    promise.finally(() => {
      if (inflightMap.get(dedupeKey) === promise) {
        inflightMap.delete(dedupeKey);
      }
    });
  }

  return promise;
}