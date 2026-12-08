import { Navigate, Route, Routes } from "react-router-dom";
import { useApp } from "./providers";
import { AppShell } from "./components/layout/AppShell";
import { DashboardPage } from "./pages/DashboardPage";
import { ProviderPage } from "./pages/ProviderPage";
import { ClustersPage } from "./pages/ClustersPage";
import { GpusPage } from "./pages/GpusPage";
import { WorkloadsPage } from "./pages/WorkloadsPage";
import { RevenuePage } from "./pages/RevenuePage";
import { SettingsPage } from "./pages/SettingsPage";
import { LoginPage } from "./pages/LoginPage";

function ProtectedLayout() {
  const { accessToken } = useApp();

  if (!accessToken) return <Navigate to="/login" replace />;

  return <AppShell />;
}

export function AppRoutes() {
  const { accessToken } = useApp();

  return (
    <Routes>
      <Route
        path="/login"
        element={accessToken ? <Navigate to="/" replace /> : <LoginPage />}
      />
      <Route element={<ProtectedLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="provider" element={<ProviderPage />} />
        <Route path="clusters" element={<ClustersPage />} />
        <Route path="gpus" element={<GpusPage />} />
        <Route path="workloads" element={<WorkloadsPage />} />
        <Route path="revenue" element={<RevenuePage />} />
        <Route path="settings" element={<SettingsPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}