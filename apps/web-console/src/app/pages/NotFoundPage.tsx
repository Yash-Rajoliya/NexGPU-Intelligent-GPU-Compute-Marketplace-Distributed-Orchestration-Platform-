import { Link } from "react-router-dom";

export function NotFoundPage() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center bg-slate-50 px-4 text-center">
      <p className="text-sm font-semibold uppercase tracking-widest text-slate-500">Error 404</p>
      <h1 className="mt-3 text-3xl font-semibold text-slate-900">Page not found</h1>
      <p className="mt-2 text-slate-600">The page may have moved or the address may be incorrect.</p>
      <Link to="/" className="mt-6 rounded-lg bg-slate-900 px-4 py-2 text-sm text-white">Back to dashboard</Link>
    </main>
  );
}