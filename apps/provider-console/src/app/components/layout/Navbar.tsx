import { useNavigate } from "react-router-dom";
import { useApp } from "../../providers";
import { Button } from "../common/Button";

export function Navbar() {
  const navigate = useNavigate();
  const { user, clearSession } = useApp();

  function signOut() {
    clearSession();
    navigate("/login", { replace: true });
  }

  return (
    <header className="sticky top-0 z-30 border-b border-slate-200 bg-white">
      <div className="mx-auto flex h-16 max-w-screen-2xl items-center justify-between px-4 sm:px-6">
        <a href="/" className="font-semibold tracking-tight text-slate-900">
          DGCM <span className="text-blue-600">Provider</span>
        </a>
        <div className="flex items-center gap-3">
          <span className="hidden text-sm text-slate-600 sm:inline">
            {user.displayName || user.email}
          </span>
          <Button size="sm" variant="secondary" onClick={signOut}>Sign out</Button>
        </div>
      </div>
    </header>
  );
}