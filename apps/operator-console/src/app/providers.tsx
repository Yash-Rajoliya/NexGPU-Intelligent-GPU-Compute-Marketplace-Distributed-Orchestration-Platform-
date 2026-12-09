import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? "").replace(/\/$/, "");
const TOKEN_KEY = "dgcm.operator.accessToken";
const USER_KEY = "dgcm.operator.user";

export interface OperatorUser {
  id: string;
  email: string;
  displayName?: string;
  roles?: string[];
}

interface OperatorAuthValue {
  token: string | null;
  user: OperatorUser | null;
  setSession: (token: string, user: OperatorUser) => void;
  logout: () => void;
}

const OperatorAuthContext = createContext<OperatorAuthValue | null>(null);

function readUser(): OperatorUser | null {
  const raw = sessionStorage.getItem(USER_KEY);
  if (!raw) return null;

  try {
    return JSON.parse(raw) as OperatorUser;
  } catch {
    sessionStorage.removeItem(USER_KEY);
    return null;
  }
}

export function OperatorProviders({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(
    () => sessionStorage.getItem(TOKEN_KEY),
  );
  const [user, setUser] = useState<OperatorUser | null>(readUser);

  const setSession = useCallback((nextToken: string, nextUser: OperatorUser) => {
    sessionStorage.setItem(TOKEN_KEY, nextToken);
    sessionStorage.setItem(USER_KEY, JSON.stringify(nextUser));
    setToken(nextToken);
    setUser(nextUser);
  }, []);

  const logout = useCallback(() => {
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(USER_KEY);
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    const handler = () => logout();
    window.addEventListener("dgcm:unauthorized", handler);
    return () => window.removeEventListener("dgcm:unauthorized", handler);
  }, [logout]);

  const value = useMemo(
    () => ({ token, user, setSession, logout }),
    [token, user, setSession, logout],
  );

  return (
    <OperatorAuthContext.Provider value={value}>
      {children}
    </OperatorAuthContext.Provider>
  );
}

export function useOperatorAuth() {
  const value = useContext(OperatorAuthContext);
  if (!value) {
    throw new Error("useOperatorAuth must be used inside OperatorProviders");
  }
  return value;
}

export class OperatorApiError extends Error {
  constructor(
    message: string,
    public readonly status: number,
  ) {
    super(message);
    this.name = "OperatorApiError";
  }
}

export async function operatorRequest<T>(path: string): Promise<T> {
  const token = sessionStorage.getItem(TOKEN_KEY);
  const response = await fetch(
    `${API_BASE_URL}${path.startsWith("/") ? path : `/${path}`}`,
    {
      headers: {
        Accept: "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    },
  );

  const text = await response.text();
  let payload: unknown;

  if (text) {
    try {
      payload = JSON.parse(text);
    } catch {
      payload = text;
    }
  }

  if (!response.ok) {
    if (response.status === 401) {
      window.dispatchEvent(new CustomEvent("dgcm:unauthorized"));
    }

    const message =
      typeof payload === "object" &&
      payload !== null &&
      "message" in payload &&
      typeof payload.message === "string"
        ? payload.message
        : `Request failed (${response.status})`;

    throw new OperatorApiError(message, response.status);
  }

  return payload as T;
}

export interface OperatorRecord {
  id?: string;
  name?: string;
  status?: string;
  region?: string;
  createdAt?: string;
  updatedAt?: string;
  [key: string]: unknown;
}

export async function operatorCollection(
  path: string,
): Promise<OperatorRecord[]> {
  const result = await operatorRequest<
    OperatorRecord[] | { items?: OperatorRecord[]; content?: OperatorRecord[] }
  >(path);

  if (Array.isArray(result)) return result;
  return result.items ?? result.content ?? [];
}

export function operatorErrorMessage(error: unknown): string {
  return error instanceof Error ? error.message : "An unexpected error occurred";
}