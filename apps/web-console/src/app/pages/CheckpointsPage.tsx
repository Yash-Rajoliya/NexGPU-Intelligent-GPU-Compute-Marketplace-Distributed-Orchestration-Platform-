import { useEffect, useState } from "react";
import { CheckpointTable, type CheckpointRow } from "../components/checkpoints/CheckpointTable";
import { MigrationStatus } from "../components/checkpoints/MigrationStatus";
import { useApi } from "../providers";

export function CheckpointsPage() {
  const api = useApi();
  const [items, setItems] = useState<CheckpointRow[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: CheckpointRow[] }>("/v1/checkpoints")
      .then((result) => active && setItems(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load checkpoints"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">Checkpoints & Migrations</h1>
        <p className="mt-1 text-sm text-slate-500">Review checkpoint availability and workload migration state.</p>
      </header>
      <MigrationStatus />
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <CheckpointTable items={items} />
    </section>
  );
}