import type { ReactNode } from "react";
import { Navbar } from "./Navbar";
import { Sidebar } from "./Sidebar";

interface AppShellProps {
  children: ReactNode;
  title?: string;
}

export function AppShell({ children, title }: AppShellProps) {
  return (
    <div className="min-h-screen bg-slate-100 text-slate-900">
      <Navbar />
      <div className="mx-auto grid max-w-screen-2xl gap-6 p-4 md:grid-cols-[220px_minmax(0,1fr)] md:p-6">
        <Sidebar />
        <main className="min-w-0" aria-label={title ?? "Operator content"}>
          {children}
        </main>
      </div>
    </div>
  );
}