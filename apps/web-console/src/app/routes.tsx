import { Navigate, Route, Routes } from "react-router-dom";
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

function ProtectedShell() {
  const { user } = useApp();
  if (!user) return <Navigate to="/login" replace />;
  return <AppShell />;
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedShell />}>
        <Route index element={<DashboardPage />} />
        <Route path="/workloads" element={<WorkloadsPage />} />
        <Route path="/workloads/:workloadId" element={<WorkloadDetailsPage />} />
        <Route path="/marketplace" element={<MarketplacePage />} />
        <Route path="/bids" element={<BidsPage />} />
        <Route path="/capacity" element={<CapacityPage />} />
        <Route path="/clusters" element={<ClustersPage />} />
        <Route path="/checkpoints" element={<CheckpointsPage />} />
        <Route path="/billing" element={<BillingPage />} />
        <Route path="/usage" element={<UsagePage />} />
        <Route path="/alerts" element={<AlertsPage />} />
        <Route path="/settings" element={<SettingsPage />} />
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}