import { useEffect, useState } from "react";
import { ClusterTable, type ClusterRow } from "../components/capacity/ClusterTable";
import { useApi } from "../providers";

export function ClustersPage() {
  const api = useApi();
  const [items, setItems] = useState<ClusterRow[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: ClusterRow[] }>("/v1/capacity/clusters")
      .then((result) => active && setItems(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load clusters"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">Clusters</h1>
        <p className="mt-1 text-sm text-slate-500">Cluster status and registered GPU resources.</p>
      </header>
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <ClusterTable items={items} />
    </section>
  );
}