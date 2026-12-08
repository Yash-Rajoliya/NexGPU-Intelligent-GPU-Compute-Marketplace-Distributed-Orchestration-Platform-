import { useEffect, useState } from "react";
import { InvoiceSummary, type Invoice } from "../components/billing/InvoiceSummary";
import { UsageSummary } from "../components/billing/UsageSummary";
import { useApi } from "../providers";

export function BillingPage() {
  const api = useApi();
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    api<{ items: Invoice[] }>("/v1/billing/invoices")
      .then((result) => active && setInvoices(result.items ?? []))
      .catch((e: { message?: string }) => active && setError(e.message ?? "Unable to load invoices"));
    return () => { active = false; };
  }, [api]);

  return (
    <section className="space-y-5">
      <header>
        <h1 className="text-2xl font-semibold">Billing</h1>
        <p className="mt-1 text-sm text-slate-500">Invoices, account balances, and compute charges.</p>
      </header>
      <UsageSummary />
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <InvoiceSummary invoices={invoices} />
    </section>
  );
}