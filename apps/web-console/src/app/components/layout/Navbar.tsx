import { Link } from "react-router-dom";
import { useApp } from "../../providers";

export function Navbar({ onMenuClick }: { onMenuClick: () => void }) {
  const { user, clearSession } = useApp();

  return (
    <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 md:px-6">
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={onMenuClick}
          aria-label="Toggle navigation"
          className="rounded-lg border px-3 py-2 text-sm lg:hidden"
        >
          ☰
        </button>
        <Link to="/" className="font-bold tracking-tight text-slate-900">
          DGCM <span className="font-normal text-slate-500">Console</span>
        </Link>
      </div>
      <div className="flex items-center gap-3">
        <span className="hidden text-sm text-slate-600 sm:inline">
          {user?.displayName || user?.email}
        </span>
        <button
          type="button"
          onClick={clearSession}
          className="rounded-lg border border-slate-300 px-3 py-2 text-sm hover:bg-slate-50"
        >
          Sign out
        </button>
      </div>
    </header>
  );
}