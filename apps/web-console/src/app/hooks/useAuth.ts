import { useCallback, useEffect, useState } from "react";
import { useApp } from "../providers";
import { ApiError, setUnauthorizedHandler } from "../services/api";
import * as authService from "../services/auth";

export function useAuth() {
  const { user, accessToken, setSession, clearSession } = useApp();
  const [authLoading, setAuthLoading] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);

  const handleSessionExpired = useCallback(() => {
    setAuthError("Your session has expired. Please sign in again.");
    clearSession();
  }, [clearSession]);

  useEffect(() => {
    setUnauthorizedHandler(handleSessionExpired);
    return () => {
      setUnauthorizedHandler(undefined);
    };
  }, [handleSessionExpired]);

  const login = useCallback(
    async (email: string, password: string) => {
      setAuthLoading(true);
      setAuthError(null);
      try {
        const session = await authService.login({ email, password });
        setSession(session);
        return session.user;
      } catch (err) {
        const message =
          err instanceof Error ? err.message : "Unable to sign in.";
        setAuthError(message);
        throw err;
      } finally {
        setAuthLoading(false);
      }
    },
    [setSession],
  );

  const logout = useCallback(async () => {
    setAuthLoading(true);
    setAuthError(null);
    const currentToken = accessToken;
    try {
      await authService.logout(currentToken);
    } catch (err) {
      if (!(err instanceof ApiError && err.isUnauthorized)) {
        setAuthError(
          err instanceof Error ? err.message : "Failed to notify server on logout.",
        );
      }
    } finally {
      clearSession();
      setAuthLoading(false);
    }
  }, [accessToken, clearSession]);

  const refreshProfile = useCallback(
    async (signal?: AbortSignal) => {
      if (!accessToken) return null;
      setAuthLoading(true);
      setAuthError(null);
      try {
        const profile = await authService.getCurrentUser(accessToken, signal);
        setSession({ accessToken, user: profile });
        return profile;
      } catch (err) {
        if (err instanceof ApiError && err.isUnauthorized) {
          handleSessionExpired();
          return null;
        }
        const message =
          err instanceof Error ? err.message : "Unable to refresh user profile.";
        setAuthError(message);
        throw err;
      } finally {
        setAuthLoading(false);
      }
    },
    [accessToken, handleSessionExpired, setSession],
  );

  return {
    user,
    accessToken,
    isAuthenticated: Boolean(accessToken && user),
    loading: authLoading,
    error: authError,
    login,
    logout,
    refreshProfile,
  };
}