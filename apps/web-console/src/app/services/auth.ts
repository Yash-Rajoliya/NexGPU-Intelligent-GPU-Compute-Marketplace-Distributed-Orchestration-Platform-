import type { LoginRequest, Session, UserProfile } from "../types/user";
import { apiRequest } from "./api";

export async function login(credentials: LoginRequest): Promise<Session> {
  const response = await apiRequest<{
    accessToken: string;
    user: UserProfile;
  }>("/v1/identity/login", {
    method: "POST",
    body: credentials,
  });

  if (!response.accessToken || !response.user?.id) {
    throw new Error("The identity service returned an invalid session.");
  }

  return {
    accessToken: response.accessToken,
    user: response.user,
  };
}

export async function logout(): Promise<void> {
  await apiRequest<void>("/v1/identity/logout", { method: "POST" });
}

export async function getCurrentUser(token: string): Promise<UserProfile> {
  return apiRequest<UserProfile>("/v1/identity/me", { token });
}

export async function changePassword(
  currentPassword: string,
  newPassword: string,
): Promise<void> {
  await apiRequest<void>("/v1/identity/password", {
    method: "POST",
    body: { currentPassword, newPassword },
  });
}