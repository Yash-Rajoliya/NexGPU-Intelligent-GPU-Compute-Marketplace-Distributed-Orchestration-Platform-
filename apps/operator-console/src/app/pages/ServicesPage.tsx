import { useEffect, useState } from "react";
import {
  operatorCollection,
  operatorErrorMessage,
  type OperatorRecord,
} from "../providers";

export function ServicesPage() {
  const [services, setServices] = useState<OperatorRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    operatorCollection("/v1/operator/services")
      .then((data) => { if (active) setServices(data); })
      .catch((e: unknown) => { if (active) setError(operatorErrorMessage(e)); })
      .finally(() => { if (active) setLoading(false); });

    return () => { active = false; };
  }, []);

  return (
    <section>
      <h1 className="text-2xl font-bold">Platform services</h1>
      <p className="mt-1 text-sm text-slate-600">
        Service health and operational status.
      </p>

      {loading && <p className="mt-4">Loading services…</p>}
      {error && <p role="alert" className="mt-4 text-red-700">{error}</p>}

      {!loading && !error && services.length === 0 && (
        <p className="mt-4 rounded bg-white p-4">No service records returned.</p>
      )}

      <div className="mt-5 grid gap-3 md:grid-cols-2">
        {services.map((service, index) => (
          <article
            key={service.id ?? String(service.name ?? index)}
            className="rounded-xl bg-white p-4 shadow-sm"
          >
            <div className="flex items-start justify-between gap-3">
              <h2 className="font-semibold">{service.name ?? "Unnamed service"}</h2>
              <span className="rounded bg-slate-100 px-2 py-1 text-xs">
                {service.status ?? "UNKNOWN"}
              </span>
            </div>
            <p className="mt-2 break-all text-xs text-slate-500">
              ID: {service.id ?? "—"}
            </p>
            <p className="mt-1 text-xs text-slate-500">
              Updated: {service.updatedAt ?? "—"}
            </p>
          </article>
        ))}
      </div>
    </section>
  );
}