import { useState } from "react";
import { useOperatorAuth } from "../providers";

export function SettingsPage() {
  const { user } = useOperatorAuth();
  const [autoRefresh, setAutoRefresh] = useState(true);
  const [refreshSeconds, setRefreshSeconds] = useState("30");
  const [timezone, setTimezone] = useState("local");
  const [saved, setSaved] = useState(false);

  function savePreferences(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaved(true);
  }

  return (
    <section>
      <h1 className="text-2xl font-bold">Operator settings</h1>
      <p className="mt-1 text-sm text-slate-600">
        Review your session and adjust local dashboard preferences.
      </p>

      <div className="mt-6 rounded-xl bg-white p-5 shadow-sm">
        <h2 className="font-semibold">Current session</h2>
        <dl className="mt-4 grid gap-3 sm:grid-cols-2">
          <div>
            <dt className="text-sm text-slate-500">Display name</dt>
            <dd className="mt-1 font-medium">{user?.displayName ?? "Not provided"}</dd>
          </div>
          <div>
            <dt className="text-sm text-slate-500">Email</dt>
            <dd className="mt-1 font-medium">{user?.email ?? "Not available"}</dd>
          </div>
          <div>
            <dt className="text-sm text-slate-500">Operator ID</dt>
            <dd className="mt-1 break-all font-medium">{user?.id ?? "Not available"}</dd>
          </div>
          <div>
            <dt className="text-sm text-slate-500">Roles returned by identity service</dt>
            <dd className="mt-1 font-medium">
              {user?.roles?.length ? user.roles.join(", ") : "Not provided"}
            </dd>
          </div>
        </dl>
      </div>

      <form
        onSubmit={savePreferences}
        className="mt-5 max-w-2xl rounded-xl bg-white p-5 shadow-sm"
      >
        <h2 className="font-semibold">Dashboard preferences</h2>

        <label className="mt-5 flex items-center gap-3 text-sm">
          <input
            type="checkbox"
            checked={autoRefresh}
            onChange={(event) => {
              setAutoRefresh(event.target.checked);
              setSaved(false);
            }}
            className="h-4 w-4"
          />
          Enable automatic refresh where supported
        </label>

        <label className="mt-5 block text-sm font-medium" htmlFor="refreshSeconds">
          Refresh interval
        </label>
        <select
          id="refreshSeconds"
          value={refreshSeconds}
          onChange={(event) => {
            setRefreshSeconds(event.target.value);
            setSaved(false);
          }}
          className="mt-2 w-full rounded-lg border border-slate-300 px-3 py-2"
        >
          <option value="15">15 seconds</option>
          <option value="30">30 seconds</option>
          <option value="60">60 seconds</option>
          <option value="120">2 minutes</option>
        </select>

        <label className="mt-5 block text-sm font-medium" htmlFor="timezone">
          Date and time display
        </label>
        <select
          id="timezone"
          value={timezone}
          onChange={(event) => {
            setTimezone(event.target.value);
            setSaved(false);
          }}
          className="mt-2 w-full rounded-lg border border-slate-300 px-3 py-2"
        >
          <option value="local">Browser local time</option>
          <option value="utc">UTC</option>
        </select>

        <p className="mt-3 text-xs text-slate-500">
          These preferences are currently held in this page's state. They are not
          persisted to the server or across reloads.
        </p>

        <button
          type="submit"
          className="mt-5 rounded-lg bg-blue-700 px-4 py-2 text-sm font-medium text-white hover:bg-blue-800"
        >
          Apply preferences
        </button>

        {saved && (
          <p role="status" className="mt-3 text-sm text-green-700">
            Preferences applied for this page session. Automatic refresh:{" "}
            {autoRefresh ? "enabled" : "disabled"}; interval: {refreshSeconds}s;
            time display: {timezone === "utc" ? "UTC" : "browser local"}.
          </p>
        )}
      </form>
    </section>
  );
}