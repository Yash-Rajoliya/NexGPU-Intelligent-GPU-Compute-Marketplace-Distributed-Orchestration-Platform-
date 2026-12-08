import { Link, useLocation } from "react-router-dom";

const labels: Record<string, string> = {
  workloads: "Workloads",
  marketplace: "Marketplace",
  bids: "Bids & auctions",
  capacity: "GPU capacity",
  clusters: "Clusters",
  checkpoints: "Checkpoints",
  billing: "Billing",
  usage: "Usage",
  alerts: "Alerts",
  settings: "Settings",
};

export function Breadcrumbs() {
  const { pathname } = useLocation();
  const parts = pathname.split("/").filter(Boolean);

  if (!parts.length) {
    return (
      <nav aria-label="Breadcrumb" className="mb-5 text-sm text-slate-500">
        <ol className="flex items-center gap-2">
          <li aria-current="page" className="font-medium text-slate-700">
            Home
          </li>
        </ol>
      </nav>
    );
  }

  return (
    <nav aria-label="Breadcrumb" className="mb-5 min-w-0 text-sm text-slate-500">
      <ol className="flex flex-wrap items-center gap-1.5 sm:gap-2">
        <li className="shrink-0">
          <Link to="/" className="transition hover:text-slate-900">
            Home
          </Link>
        </li>
        {parts.map((part, index) => {
          const href = `/${parts.slice(0, index + 1).join("/")}`;
          const isLast = index === parts.length - 1;
          const decoded = decodeURIComponent(part);
          const label = labels[part] ?? decoded;

          return (
            <li key={href} className="flex min-w-0 items-center gap-1.5 sm:gap-2">
              <span aria-hidden="true" className="shrink-0 text-slate-400">
                /
              </span>
              {isLast ? (
                <span
                  aria-current="page"
                  title={label}
                  className="max-w-44 truncate font-medium text-slate-900 sm:max-w-64"
                >
                  {label}
                </span>
              ) : (
                <Link
                  to={href}
                  title={label}
                  className="max-w-36 truncate transition hover:text-slate-900 sm:max-w-48"
                >
                  {label}
                </Link>
              )}
            </li>
          );
        })}
      </ol>
    </nav>
  );
}