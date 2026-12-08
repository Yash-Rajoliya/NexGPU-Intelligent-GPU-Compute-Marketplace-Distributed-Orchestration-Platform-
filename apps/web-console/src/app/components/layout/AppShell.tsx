import { useState } from "react";
import { Outlet } from "react-router-dom";
import { Navbar } from "./Navbar";
import { Sidebar } from "./Sidebar";
import { Breadcrumbs } from "./Breadcrumbs";

export function AppShell() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  return (
    <div className="min-h-screen bg-slate-50">
      <Navbar onMenuClick={() => setMobileMenuOpen((open) => !open)} />
      <div className="mx-auto flex max-w-[1800px]">
        <aside className="sticky top-16 hidden h-[calc(100vh-4rem)] w-60 shrink-0 border-r border-slate-200 bg-white lg:block">
          <Sidebar />
        </aside>

        {mobileMenuOpen && (
          <div className="fixed inset-0 z-30 lg:hidden">
            <button
              aria-label="Close navigation"
              onClick={() => setMobileMenuOpen(false)}
              className="absolute inset-0 bg-slate-900/40"
            />
            <aside className="relative z-10 h-full w-72 max-w-[85vw] bg-white shadow-xl">
              <div className="flex h-16 items-center justify-between border-b px-4">
                <span className="font-semibold">Navigation</span>
                <button onClick={() => setMobileMenuOpen(false)} aria-label="Close menu" className="rounded-lg border px-3 py-1.5">×</button>
              </div>
              <Sidebar onNavigate={() => setMobileMenuOpen(false)} />
            </aside>
          </div>
        )}

        <main className="min-w-0 flex-1 p-4 md:p-7">
          <Breadcrumbs />
          <Outlet />
        </main>
      </div>
    </div>
  );
}