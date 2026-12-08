import { Link } from "react-router-dom";
import { useApp } from "../../providers";

export function Navbar({
  onMenuClick,
  mobileMenuOpen = false,
}: {
  onMenuClick: () => void;
  mobileMenuOpen?: boolean;
}) {
  const { user, clearSession } = useApp();

  return (
    <header className="sticky top-0 z-30 flex h-16 w-full items-center justify-between gap-3 border-b border-slate-200 bg-white/95 px-4 backdrop-blur md:px-6">
      <div className="flex min-w-0 items-center gap-3">
        <button
          type="button"
          onClick={onMenuClick}
          aria-label="Toggle navigation"
          aria-expanded={mobileMenuOpen}
          className="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-lg border border-slate-300 text-sm text-slate-700 hover:bg-slate-100 lg:hidden"
        >
          ☰
        </button>
        <Link
          to="/"
          className="truncate text-base font-bold tracking-tight text-slate-900"
        >
          DGCM <span className="font-normal text-slate-500">Console</span>
        </Link>
      </div>

      <div className="flex shrink-0 items-center gap-2 sm:gap-3">
        {(user?.displayName || user?.email) && (
          <span className="hidden max-w-44 truncate text-sm text-slate-600 sm:inline md:max-w-64">
            {user?.displayName || user?.email}
          </span>
        )}
        <button
          type="button"
          onClick={clearSession}
          className="shrink-0 rounded-lg border border-slate-300 px-3 py-1.5 text-sm font-medium text-slate-700 transition hover:bg-slate-100"
        >
          Sign out
        </button>
      </div>
    </header>
  );
}