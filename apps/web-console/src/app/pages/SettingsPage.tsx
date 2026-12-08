import { useState } from "react";
import { useApp } from "../providers";

export function SettingsPage() {
  const { user } = useApp();
  const [region, setRegion] = useState("ap-south-1");
  const [currency, setCurrency] = useState("USD");
  const [message, setMessage] = useState("");

  const save = async (event: React.FormEvent) => {
    event.preventDefault();
    setMessage("Settings UI saved locally for this session. Connect the settings API to persist changes.");
  };

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">Settings</h1>
        <p className="mt-1 text-sm text-slate-500">Account and compute preferences.</p>
      </header>
      <form onSubmit={save} className="max-w-2xl space-y-5 rounded-xl border bg-white p-5">
        <div>
          <label className="mb-1 block text-sm font-medium">Account email</label>
          <input disabled value={user?.email ?? ""} className="w-full rounded-lg border bg-slate-50 px-3 py-2 text-sm" />
        </div>
        <div>
          <label htmlFor="region" className="mb-1 block text-sm font-medium">Preferred region</label>
          <select id="region" value={region} onChange={(e) => setRegion(e.target.value)} className="w-full rounded-lg border px-3 py-2 text-sm">
            <option value="ap-south-1">Asia Pacific (Mumbai)</option>
            <option value="ap-southeast-1">Asia Pacific (Singapore)</option>
            <option value="us-east-1">US East</option>
            <option value="eu-west-1">Europe West</option>
          </select>
        </div>
        <div>
          <label htmlFor="currency" className="mb-1 block text-sm font-medium">Display currency</label>
          <select id="currency" value={currency} onChange={(e) => setCurrency(e.target.value)} className="w-full rounded-lg border px-3 py-2 text-sm">
            <option value="USD">USD</option><option value="INR">INR</option><option value="EUR">EUR</option>
          </select>
        </div>
        <button className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white">Save preferences</button>
        {message && <p role="status" className="text-sm text-emerald-700">{message}</p>}
      </form>
    </section>
  );
}