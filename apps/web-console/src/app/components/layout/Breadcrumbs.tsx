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
    return <div className="mb-5 text-sm text-slate-500">Home</div>;
  }

  return (
    <nav aria-label="Breadcrumb" className="mb-5 text-sm text-slate-500">
      <ol className="flex flex-wrap items-center gap-2">
        <li><Link to="/" className="hover:text-slate-900">Home</Link></li>
        {parts.map((part, index) => {
          const href = `/${parts.slice(0, index + 1).join("/")}`;
          const isLast = index === parts.length - 1;
          const label = labels[part] ?? decodeURIComponent(part);
          return (
            <li key={href} className="flex items-center gap-2">
              <span aria-hidden="true">/</span>
              {isLast ? (
                <span aria-current="page" className="max-w-64 truncate text-slate-900">{label}</span>
              ) : (
                <Link to={href} className="hover:text-slate-900">{label}</Link>
              )}
            </li>
          );
        })}
      </ol>
    </nav>
  );
}