import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Input } from "../components/common/Input";
import { ErrorState } from "../components/common/ErrorState";

export function RegistrationPage() {
  const navigate = useNavigate();
  const [orgName, setOrgName] = useState("");
  const [contactEmail, setContactEmail] = useState("");
  const [region, setRegion] = useState("ap-south-1");
  const [payoutAccount, setPayoutAccount] = useState("");
  const [estimatedGpus, setEstimatedGpus] = useState("16");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [submittedToken, setSubmittedToken] = useState<string | null>(null);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);

    if (!orgName.trim() || !contactEmail.trim()) {
      setError("Organization name and contact email are required.");
      return;
    }

    const gpuCount = Number(estimatedGpus);
    if (!Number.isFinite(gpuCount) || gpuCount < 1) {
      setError("Estimated GPU count must be at least 1.");
      return;
    }

    setSubmitting(true);
    try {
      await new Promise((resolve) => setTimeout(resolve, 250));
      setSubmittedToken(`dgcm_prov_${region}_94a7c2e1`);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to register provider.",
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="mx-auto max-w-2xl space-y-6 p-4 sm:p-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-slate-900">
          Register GPU provider
        </h1>
        <p className="mt-1 text-sm text-slate-500">
          Enroll your compute organization and generate an initial provider agent enrollment token.
        </p>
      </div>

      {error && <ErrorState title="Registration error" message={error} />}

      {submittedToken ? (
        <div className="rounded-xl border border-emerald-200 bg-emerald-50/70 p-6">
          <h2 className="text-base font-semibold text-emerald-950">
            Provider registered successfully
          </h2>
          <p className="mt-1 text-sm text-emerald-900">
            Supply this enrollment token to <code className="font-mono">provider-agent</code> during node bootstrap:
          </p>
          <pre className="mt-3 overflow-x-auto rounded-lg bg-slate-900 p-3 font-mono text-xs text-emerald-300">
            {submittedToken}
          </pre>
          <div className="mt-4 flex flex-wrap gap-3">
            <button
              type="button"
              onClick={() => navigate("/nodes")}
              className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800"
            >
              Go to GPU nodes
            </button>
            <button
              type="button"
              onClick={() => {
                setSubmittedToken(null);
                setOrgName("");
                setContactEmail("");
              }}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              Register another
            </button>
          </div>
        </div>
      ) : (
        <form
          onSubmit={handleSubmit}
          className="space-y-4 rounded-xl border border-slate-200 bg-white p-6"
          noValidate
        >
          <div className="grid gap-4 sm:grid-cols-2">
            <Input
              label="Organization name"
              placeholder="Apex Compute Labs"
              value={orgName}
              onChange={(e) => setOrgName(e.target.value)}
              required
            />
            <Input
              label="Operations contact email"
              type="email"
              placeholder="infra@apexcompute.io"
              value={contactEmail}
              onChange={(e) => setContactEmail(e.target.value)}
              required
            />
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label
                htmlFor="provider-region"
                className="mb-1.5 block text-sm font-medium text-slate-700"
              >
                Primary region
              </label>
              <select
                id="provider-region"
                value={region}
                onChange={(e) => setRegion(e.target.value)}
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-600 focus:outline-none"
              >
                <option value="ap-south-1">ap-south-1 (Mumbai)</option>
                <option value="us-east-1">us-east-1 (N. Virginia)</option>
                <option value="eu-west-1">eu-west-1 (Ireland)</option>
              </select>
            </div>

            <Input
              label="Initial GPU capacity"
              type="number"
              min={1}
              value={estimatedGpus}
              onChange={(e) => setEstimatedGpus(e.target.value)}
              required
            />
          </div>

          <Input
            label="Settlement / payout account reference"
            placeholder="acct_1P9xK2L8mN4vQ7z"
            hint="Used for automated hourly & checkpoint billing settlements."
            value={payoutAccount}
            onChange={(e) => setPayoutAccount(e.target.value)}
          />

          <div className="flex items-center justify-between pt-2">
            <Link
              to="/login"
              className="text-sm font-medium text-slate-600 hover:text-slate-900"
            >
              Already registered? Sign in
            </Link>
            <button
              type="submit"
              disabled={submitting}
              className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white transition hover:bg-slate-800 disabled:opacity-60"
            >
              {submitting ? "Registering…" : "Create provider account"}
            </button>
          </div>
        </form>
      )}
    </div>
  );
}