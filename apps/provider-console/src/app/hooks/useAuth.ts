import { useCallback, useEffect, useState } from "react";
import * as authService from "../services/auth";
import {
  providerStore,
  type ProviderOperator,
  type ProviderSession,
  type ProviderStoreState,
} from "../store/providerStore";

export interface ProviderLoginInput {
  email: string;
  password: string;
  providerId?: string;
}

export function useAuth() {
  const [storeState, setStoreState] = useState<ProviderStoreState>(() =>
    providerStore.getState(),
  );
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setStoreState(providerStore.getState());
    return providerStore.subscribe(setStoreState);
  }, []);

  const login = useCallback(async (credentials: ProviderLoginInput) => {
    setLoading(true);
    setError(null);
    try {
      const result = (await authService.login(
        credentials as Parameters<typeof authService.login>[0],
      )) as unknown as {
        accessToken: string;
        refreshToken?: string;
        user?: {
          id: string;
          email: string;
          displayName?: string;
          role?: string;
          providerId?: string;
          providerName?: string;
        };
        operator?: ProviderOperator;
      };

      const operator: ProviderOperator = result.operator ?? {
        id: result.user?.id ?? "op-unknown",
        email: result.user?.email ?? credentials.email,
        displayName: result.user?.displayName,
        providerId:
          result.user?.providerId ?? credentials.providerId ?? "provider-default",
        providerName: result.user?.providerName,
        role: result.user?.role ?? "PROVIDER_ADMIN",
      };

      const session: ProviderSession = {
        accessToken: result.accessToken,
        refreshToken: result.refreshToken,
        operator,
      };

      providerStore.setSession(session);
      return session;
    } catch (err) {
      const message =
        err instanceof Error ? err.message : "Failed to sign in to provider console.";
      setError(message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  const logout = useCallback(async () => {
    setLoading(true);
    setError(null);
    const token = providerStore.getState().session?.accessToken;
    try {
      if (token) {
        await authService.logout(token);
      }
    } catch {
      // Clear local session regardless of server logout outcome
    } finally {
      providerStore.clearSession();
      setLoading(false);
    }
  }, []);

  return {
    session: storeState.session,
    operator: storeState.session?.operator ?? null,
    accessToken: storeState.session?.accessToken ?? null,
    isAuthenticated: Boolean(
      storeState.session?.accessToken && storeState.session?.operator,
    ),
    loading,
    error,
    login,
    logout,
  };
}