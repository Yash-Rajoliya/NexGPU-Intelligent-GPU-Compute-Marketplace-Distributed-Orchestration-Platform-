import { useState } from "react";
import { useApi } from "../../providers";

export function WorkloadForm({ onCreated }: { onCreated: () => void }) {
  const api = useApi();
  const [name, setName] = useState("");
  const [image, setImage] = useState("");
  const [command, setCommand] = useState("python train.py");
  const [gpuCount, setGpuCount] = useState(1);
  const [region, setRegion] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setSubmitting(true);
    setError("");
    try {
      await api("/v1/workloads", {
        method: "POST",
        body: JSON.stringify({
          name: name.trim(),
          image: image.trim(),
          command: command.trim(),
          resources: { gpuCount, region: region || undefined },
        }),
      });
      onCreated();
    } catch (e) {
      setError((e as { message?: string }).message ?? "Unable to create workload");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={submit} className="grid gap-4 rounded-xl border bg-white p-5 md:grid-cols-2">
      <div className="md:col-span-2">
        <h2 className="font-semibold">Create workload</h2>
        <p className="mt-1 text-sm text-slate-500">Only submit images and commands approved by your organization.</p>
      </div>
      {error && <p role="alert" className="md:col-span-2 text-sm text-red-700">{error}</p>}
      <div>
        <label htmlFor="workload-name" className="mb-1 block text-sm font-medium">Name</label>
        <input id="workload-name" required maxLength={120} value={name} onChange={(e) => setName(e.target.value)} className="w-full rounded-lg border px-3 py-2 text-sm" />
      </div>
      <div>
        <label htmlFor="workload-image" className="mb-1 block text-sm font-medium">Container image</label>
        <input id="workload-image" required maxLength={512} value={image} onChange={(e) => setImage(e.target.value)} placeholder="registry.example.com/team/image:tag" className="w-full rounded-lg border px-3 py-2 text-sm" />
      </div>
      <div>
        <label htmlFor="workload-command" className="mb-1 block text-sm font-medium">Entrypoint / command</label>
        <input id="workload-command" required maxLength={2048} value={command} onChange={(e) => setCommand(e.target.value)} className="w-full rounded-lg border px-3 py-2 text-sm" />
      </div>
      <div>
        <label htmlFor="gpu-count" className="mb-1 block text-sm font-medium">GPU count</label>
        <input id="gpu-count" type="number" min={0} max={64} required value={gpuCount} onChange={(e) => setGpuCount(Number(e.target.value))} className="w-full rounded-lg border px-3 py-2 text-sm" />
      </div>
      <div>
        <label htmlFor="workload-region" className="mb-1 block text-sm font-medium">Preferred region (optional)</label>
        <input id="workload-region" value={region} onChange={(e) => setRegion(e.target.value)} className="w-full rounded-lg border px-3 py-2 text-sm" />
      </div>
      <div className="flex items-end">
        <button disabled={submitting} className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white disabled:opacity-60">
          {submitting ? "Submitting…" : "Submit workload"}
        </button>
      </div>
    </form>
  );
}