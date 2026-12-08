import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from "react";

export type ApiError = {
  status: number;
  message: string;
};

type AuthUser = {
  id: string;
  tenantId: string;
  email: string;
  displayName: string;
};

type AppContextValue = {
  user: AuthUser | null;
  token: string | null;
  setSession: (user: AuthUser, token: string) => void;
  clearSession: () => void;
  request: <T>(path: string, init?: RequestInit) => Promise<T>;
};

const AppContext = createContext<AppContextValue | null>(null);

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? "/api").replace(/\/$/, "");

export function AppProviders({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [token, setToken] = useState<string | null>(null);

  const setSession = useCallback((nextUser: AuthUser, nextToken: string) => {
    setUser(nextUser);
    setToken(nextToken);
  }, []);

  const clearSession = useCallback(() => {
    setUser(null);
    setToken(null);
  }, []);

  const request = useCallback(
    async <T,>(path: string, init: RequestInit = {}): Promise<T> => {
      const headers = new Headers(init.headers);
      if (init.body && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
      }
      if (token) headers.set("Authorization", `Bearer ${token}`);

      const response = await fetch(`${API_BASE_URL}${path}`, {
        ...init,
        headers,
      });

      if (response.status === 204) return undefined as T;

      const contentType = response.headers.get("content-type") ?? "";
      const body = contentType.includes("application/json")
        ? await response.json().catch(() => null)
        : await response.text().catch(() => "");

      if (!response.ok) {
        const message =
          body && typeof body === "object" && "detail" in body
            ? String((body as { detail: unknown }).detail)
            : body && typeof body === "object" && "message" in body
              ? String((body as { message: unknown }).message)
              : `Request failed (${response.status})`;
        throw { status: response.status, message } satisfies ApiError;
      }

      return body as T;
    },
    [token],
  );

  const value = useMemo(
    () => ({ user, token, setSession, clearSession, request }),
    [user, token, setSession, clearSession, request],
  );

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp() {
  const value = useContext(AppContext);
  if (!value) throw new Error("useApp must be used inside AppProviders");
  return value;
}

export function useApi() {
  return useApp().request;
}