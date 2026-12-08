import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useApp } from "../providers";
import { apiRequest } from "../services/api";
import type { UserProfile } from "../types/user";
import type { ProviderProfile } from "../providers";
import { Button } from "../components/common/Button";
import { Input } from "../components/common/Input";
import { Card } from "../components/common/Card";

interface LoginResponse {
  accessToken: string;
  user: UserProfile;
  provider: ProviderProfile;
}

export function LoginPage() {
  const navigate = useNavigate();
  const { setSession } = useApp();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading(true);
    setError("");

    try {
      const response = await apiRequest<LoginResponse>("/v1/identity/login", {
        method: "POST",
        body: { email, password },
      });

      if (!response.accessToken || !response.user || !response.provider) {
        throw new Error("Your account is not linked to a provider profile.");
      }

      setSession({
        accessToken: response.accessToken,
        user: response.user,
        provider: response.provider,
      });
      navigate("/", { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Sign-in failed.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-slate-100 p-4">
      <Card title="Provider sign in" description="Sign in to manage your GPU infrastructure." className="w-full max-w-md">
        <form className="space-y-4" onSubmit={submit}>
          <Input
            label="Email"
            type="email"
            autoComplete="username"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          />
          <Input
            label="Password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          />
          {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
          <Button type="submit" block loading={loading} disabled={loading}>
            Sign in
          </Button>
        </form>
      </Card>
    </main>
  );
}