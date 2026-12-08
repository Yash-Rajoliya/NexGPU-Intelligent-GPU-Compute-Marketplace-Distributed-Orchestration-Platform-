import { useCallback } from "react";
import { useApp } from "../providers";
import { apiRequest, type RequestOptions } from "../services/api";

export function useApi() {
  const { accessToken, clearSession } = useApp();

  const request = useCallback(async <T,>(
    path: string,
    options: RequestOptions = {},
  ): Promise<T> => {
    try {
      return await apiRequest<T>(path, {
        ...options,
        token: options.token ?? accessToken ?? undefined,
      });
    } catch (error) {
      if (error instanceof Error && error.name === "UnauthorizedError") {
        clearSession();
      }
      throw error;
    }
  }, [accessToken, clearSession]);

  return { request };
}