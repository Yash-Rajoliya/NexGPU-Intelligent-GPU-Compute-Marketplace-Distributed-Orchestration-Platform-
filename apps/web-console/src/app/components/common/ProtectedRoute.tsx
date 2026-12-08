import type { ReactNode } from "react";
import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useApp } from "../../providers";
import { Loading } from "../common/Loading";

export function ProtectedRoute({
  children,
  requiredRole,
  redirectTo = "/login",
}: {
  children?: ReactNode;
  requiredRole?: string;
  redirectTo?: string;
}) {
  const { user, isLoading } = useApp() as {
    user: { role?: string } | null;
    isLoading?: boolean;
  };
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="mx-auto max-w-xl p-6">
        <Loading label="Verifying session…" rows={2} />
      </div>
    );
  }

  if (!user) {
    return <Navigate to={redirectTo} replace state={{ from: location }} />;
  }

  if (requiredRole && user.role && user.role !== requiredRole) {
    return <Navigate to="/" replace />;
  }

  return <>{children ?? <Outlet />}</>;
}