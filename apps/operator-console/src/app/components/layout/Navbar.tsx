import { Link } from "react-router-dom";
import { useOperatorAuth } from "../../providers";

export function Navbar() {
  const { user, logout } = useOperatorAuth();

  return (
    <header className="flex flex-wrap items-center justify-between gap-4 bg-slate-950 px-5 py-4 text-white md:px-6">
      <Link to="/" className="rounded focus-visible:outline-white">
        <span className="block text-lg font-bold">DGCM Operations</span>
        <span className="block text-xs text-slate-300">
          GPU Compute Marketplace
        </span>
      </Link>

      <div className="flex items-center gap-3">
        <div className="hidden text-right sm:block">
          <p className="text-sm font-medium">
            {user?.displayName ?? user?.email ?? "Operator"}
          </p>
          <p className="text-xs text-slate-300">
            {user?.roles?.join(", ") ?? "Operator session"}
          </p>
        </div>
        <button
          type="button"
          onClick={logout}
          className="rounded-lg border border-slate-600 px-3 py-2 text-sm hover:bg-slate-800"
        >
          Sign out
        </button>
      </div>
    </header>
  );
}