import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { useOperatorAuth, type OperatorUser } from "../providers";

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? "").replace(/\/$/, "");

interface LoginResponse {
  accessToken: string;
  user: OperatorUser;
}

export function LoginPage() {
  const navigate = useNavigate();
  const { token, setSession } = useOperatorAuth();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setSubmitting(true);

    try {
      const response = await fetch(`${API_BASE_URL}/v1/identity/login`, {
        method: "POST",
        headers: {
          Accept: "application/json",
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ email: email.trim(), password }),
      });

      const payload: unknown = await response.json().catch(() => null);

      if (!response.ok) {
        const message =
          typeof payload === "object" &&
          payload !== null &&
          "message" in payload &&
          typeof payload.message === "string"
            ? payload.message
            : "Sign-in failed. Check your credentials and try again.";
        throw new Error(message);
      }

      if (
        typeof payload !== "object" ||
        payload === null ||
        !("accessToken" in payload) ||
        typeof payload.accessToken !== "string" ||
        !("user" in payload) ||
        typeof payload.user !== "object" ||
        payload.user === null ||
        !("id" in payload.user) ||
        typeof payload.user.id !== "string" ||
        !("email" in payload.user) ||
        typeof payload.user.email !== "string"
      ) {
        throw new Error("The identity service returned an unexpected session format.");
      }

      const session = payload as LoginResponse;
      const roles = session.user.roles ?? [];

      if (!roles.some((role) => ["OPERATOR", "ADMIN", "PLATFORM_ADMIN"].includes(role.toUpperCase()))) {
        throw new Error("This account does not have an operator role.");
      }

      setSession(session.accessToken, session.user);
      navigate("/", { replace: true });
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to sign in");
    } finally {
      setSubmitting(false);
    }
  }

  if (token) {
    return (
      <main className="mx-auto max-w-md p-8">
        <p>You are already signed in.</p>
        <button
          type="button"
          className="mt-4 rounded bg-blue-700 px-4 py-2 text-white"
          onClick={() => navigate("/", { replace: true })}
        >
          Open operator console
        </button>
      </main>
    );
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-slate-100 p-4">
      <form
        onSubmit={submit}
        className="w-full max-w-md rounded-2xl bg-white p-7 shadow-sm"
      >
        <p className="text-sm font-semibold uppercase tracking-wide text-blue-700">
          DGCM Operations
        </p>
        <h1 className="mt-2 text-2xl font-bold">Operator sign in</h1>
        <p className="mt-2 text-sm text-slate-600">
          Sign in with an account authorized for platform operations.
        </p>

        {error && (
          <p role="alert" className="mt-5 rounded-lg bg-red-50 p-3 text-sm text-red-800">
            {error}
          </p>
        )}

        <label className="mt-5 block text-sm font-medium" htmlFor="email">
          Email
        </label>
        <input
          id="email"
          type="email"
          autoComplete="username"
          required
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          className="mt-2 w-full rounded-lg border border-slate-300 px-3 py-2"
        />

        <label className="mt-4 block text-sm font-medium" htmlFor="password">
          Password
        </label>
        <input
          id="password"
          type="password"
          autoComplete="current-password"
          required
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          className="mt-2 w-full rounded-lg border border-slate-300 px-3 py-2"
        />

        <button
          type="submit"
          disabled={submitting}
          className="mt-6 w-full rounded-lg bg-blue-700 px-4 py-2.5 font-medium text-white hover:bg-blue-800 disabled:cursor-not-allowed disabled:opacity-50"
        >
          {submitting ? "Signing in…" : "Sign in"}
        </button>

        <p className="mt-4 text-xs text-slate-500">
          Operator privileges must also be enforced by the backend. A client-side
          role check is not an authorization boundary.
        </p>
      </form>
    </main>
  );
}