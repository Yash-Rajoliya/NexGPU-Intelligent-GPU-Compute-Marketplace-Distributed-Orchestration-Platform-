import { NavLink, Navigate, Route, Routes } from "react-router-dom";
import { DashboardPage } from "./pages/DashboardPage";
import { ServicesPage } from "./pages/ServicesPage";
import { ProvidersPage } from "./pages/ProvidersPage";
import { ClustersPage } from "./pages/ClustersPage";
import { GpusPage } from "./pages/GpusPage";
import { WorkloadsPage } from "./pages/WorkloadsPage";
import { IncidentsPage } from "./pages/IncidentsPage";
import { AuditLogsPage } from "./pages/AuditLogsPage";
import { useOperatorAuth } from "./providers";

const navigation = [
  { to: "/", label: "Dashboard" },
  { to: "/services", label: "Services" },
  { to: "/providers", label: "Providers" },
  { to: "/clusters", label: "Clusters" },
  { to: "/gpus", label: "GPUs" },
  { to: "/workloads", label: "Workloads" },
  { to: "/incidents", label: "Incidents" },
  { to: "/audit-logs", label: "Audit logs" },
];

export function OperatorRoutes() {
  const { user, logout } = useOperatorAuth();

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900">
      <header className="flex flex-wrap items-center justify-between gap-4 bg-slate-950 px-6 py-4 text-white">
        <div>
          <div className="text-lg font-bold">DGCM Operations</div>
          <div className="text-xs text-slate-300">
            Dynamic GPU Cluster & AI Compute Marketplace
          </div>
        </div>
        <div className="flex items-center gap-3">
          <span className="text-sm">{user?.email ?? "Operator"}</span>
          <button
            className="rounded border border-slate-600 px-3 py-1.5 text-sm hover:bg-slate-800"
            onClick={logout}
          >
            Sign out
          </button>
        </div>
      </header>

      <div className="mx-auto grid max-w-screen-2xl gap-6 p-4 md:grid-cols-[220px_1fr] md:p-6">
        <nav
          aria-label="Operations navigation"
          className="flex flex-wrap content-start gap-2 md:flex-col"
        >
          {navigation.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === "/"}
              className={({ isActive }) =>
                `rounded-lg px-3 py-2 text-sm ${
                  isActive
                    ? "bg-blue-700 text-white"
                    : "bg-white text-slate-700 hover:bg-slate-200"
                }`
              }
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <main className="min-w-0">
          <Routes>
            <Route path="/" element={<DashboardPage />} />
            <Route path="/services" element={<ServicesPage />} />
            <Route path="/providers" element={<ProvidersPage />} />
            <Route path="/clusters" element={<ClustersPage />} />
            <Route path="/gpus" element={<GpusPage />} />
            <Route path="/workloads" element={<WorkloadsPage />} />
            <Route path="/incidents" element={<IncidentsPage />} />
            <Route path="/audit-logs" element={<AuditLogsPage />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>
      </div>
    </div>
  );
}