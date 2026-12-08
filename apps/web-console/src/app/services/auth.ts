import type { LoginRequest, Session, UserProfile } from "../types/user";
import { ApiError, apiRequest } from "./api";

export async function login(
  credentials: LoginRequest,
  signal?: AbortSignal,
): Promise<Session> {
  const email = credentials.email.trim().toLowerCase();
  const response = await apiRequest<{
    accessToken: string;
    refreshToken?: string;
    expiresAt?: string;
    user: UserProfile;
  }>("/v1/identity/login", {
    method: "POST",
    body: { ...credentials, email },
    signal,
  });

  if (!response?.accessToken || !response?.user?.id) {
    throw new ApiError(
      "The identity service returned an invalid session payload.",
      502,
      "INVALID_SESSION",
    );
  }

  return {
    accessToken: response.accessToken,
    refreshToken: response.refreshToken,
    expiresAt: response.expiresAt,
    user: response.user,
  };
}

export async function logout(
  token?: string | null,
  signal?: AbortSignal,
): Promise<void> {
  if (!token) return;
  try {
    await apiRequest<void>("/v1/identity/logout", {
      method: "POST",
      token,
      signal,
    });
  } catch (err) {
    // Ignore already-expired tokens when clearing local session state.
    if (err instanceof ApiError && err.status === 401) {
      return;
    }
    throw err;
  }
}

export async function getCurrentUser(
  token: string,
  signal?: AbortSignal,
): Promise<UserProfile> {
  if (!token) {
    throw new ApiError("Authentication token is required.", 401, "MISSING_TOKEN");
  }
  return apiRequest<UserProfile>("/v1/identity/me", {
    token,
    signal,
    dedupeKey: `GET:/v1/identity/me:${token}`,
  });
}

export async function changePassword(
  currentPassword: string,
  newPassword: string,
  token?: string | null,
  signal?: AbortSignal,
): Promise<void> {
  await apiRequest<void>("/v1/identity/password", {
    method: "POST",
    token,
    body: { currentPassword, newPassword },
    signal,
  });
}