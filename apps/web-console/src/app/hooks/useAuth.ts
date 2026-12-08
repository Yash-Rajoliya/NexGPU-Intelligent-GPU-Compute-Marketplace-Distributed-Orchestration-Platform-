import { useCallback } from "react";
import { useApp } from "../providers";
import * as authService from "../services/auth";

export function useAuth() {
  const { user, accessToken, setSession, clearSession } = useApp();

  const login = useCallback(async (email: string, password: string) => {
    const session = await authService.login({ email, password });
    setSession(session);
    return session.user;
  }, [setSession]);

  const logout = useCallback(async () => {
    try {
      await authService.logout();
    } finally {
      clearSession();
    }
  }, [clearSession]);

  return {
    user,
    accessToken,
    isAuthenticated: Boolean(accessToken && user),
    login,
    logout,
  };
}