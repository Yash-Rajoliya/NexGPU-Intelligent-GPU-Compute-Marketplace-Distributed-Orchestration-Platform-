import { useEffect } from "react";
import { Navigate, Outlet, Route, Routes, useLocation } from "react-router-dom";
import { useApp } from "./providers";
import { AppShell } from "./components/layout/AppShell";
import { DashboardPage } from "./pages/DashboardPage";
import { WorkloadsPage } from "./pages/WorkloadsPage";
import { WorkloadDetailsPage } from "./pages/WorkloadDetailsPage";
import { MarketplacePage } from "./pages/MarketplacePage";
import { BidsPage } from "./pages/BidsPage";
import { CapacityPage } from "./pages/CapacityPage";
import { ClustersPage } from "./pages/ClustersPage";
import { CheckpointsPage } from "./pages/CheckpointsPage";
import { BillingPage } from "./pages/BillingPage";
import { UsagePage } from "./pages/UsagePage";
import { AlertsPage } from "./pages/AlertsPage";
import { SettingsPage } from "./pages/SettingsPage";
import { LoginPage } from "./pages/LoginPage";
import { NotFoundPage } from "./pages/NotFoundPage";

function ScrollManager() {
  const { pathname, hash } = useLocation();

  useEffect(() => {
    if (hash) {
      const target = document.getElementById(hash.slice(1));
      if (target) {
        target.scrollIntoView({ behavior: "smooth" });
        return;
      }
    }
    window.scrollTo({ top: 0, left: 0, behavior: "instant" as ScrollBehavior });
  }, [pathname, hash]);

  return null;
}

function ProtectedShell() {
  const { user } = useApp();
  const location = useLocation();

  if (!user) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  return (
    <AppShell>
      <Outlet />
    </AppShell>
  );
}

export function AppRoutes() {
  return (
    <>
      <ScrollManager />
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route element={<ProtectedShell />}>
          <Route index element={<DashboardPage />} />
          <Route path="workloads" element={<WorkloadsPage />} />
          <Route path="workloads/:workloadId" element={<WorkloadDetailsPage />} />
          <Route path="marketplace" element={<MarketplacePage />} />
          <Route path="bids" element={<BidsPage />} />
          <Route path="capacity" element={<CapacityPage />} />
          <Route path="clusters" element={<ClustersPage />} />
          <Route path="checkpoints" element={<CheckpointsPage />} />
          <Route path="billing" element={<BillingPage />} />
          <Route path="usage" element={<UsagePage />} />
          <Route path="alerts" element={<AlertsPage />} />
          <Route path="settings" element={<SettingsPage />} />
        </Route>
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </>
  );
}