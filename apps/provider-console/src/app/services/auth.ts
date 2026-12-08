import { apiRequest } from "./api";
import type { ProviderSession } from "../types/provider";

const TOKEN_KEY = "dgcm.provider.accessToken";
const USER_KEY = "dgcm.provider.user";

export async function login(email: string, password: string) {
  const session = await apiRequest<ProviderSession>("/v1/identity/login", {
    method: "POST",
    body: { email, password },
  });

  sessionStorage.setItem(TOKEN_KEY, session.accessToken);
  sessionStorage.setItem(USER_KEY, JSON.stringify(session.user));
  return session;
}

export function logout() {
  sessionStorage.removeItem(TOKEN_KEY);
  sessionStorage.removeItem(USER_KEY);
}

export function getStoredToken(): string | null {
  return sessionStorage.getItem(TOKEN_KEY);
}

export function getStoredUser(): ProviderSession["user"] | null {
  const value = sessionStorage.getItem(USER_KEY);
  if (!value) return null;

  try {
    return JSON.parse(value) as ProviderSession["user"];
  } catch {
    logout();
    return null;
  }
}