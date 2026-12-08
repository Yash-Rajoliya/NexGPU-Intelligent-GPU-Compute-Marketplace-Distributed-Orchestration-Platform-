import { NavLink, useLocation } from "react-router-dom";

const links = [
  { to: "/", label: "Dashboard", end: true },
  { to: "/workloads", label: "Workloads", matchPrefixes: ["/workloads"] },
  { to: "/marketplace", label: "Marketplace" },
  { to: "/bids", label: "Bids & auctions" },
  { to: "/capacity", label: "GPU capacity" },
  { to: "/clusters", label: "Clusters" },
  { to: "/checkpoints", label: "Checkpoints" },
  { to: "/billing", label: "Billing" },
  { to: "/usage", label: "Usage" },
  { to: "/alerts", label: "Alerts" },
  { to: "/settings", label: "Settings" },
];

export function Sidebar({ onNavigate }: { onNavigate?: () => void }) {
  const { pathname } = useLocation();

  return (
    <nav aria-label="Main navigation" className="space-y-1 p-3">
      {links.map((link) => {
        const prefixActive =
          link.matchPrefixes?.some(
            (prefix) => pathname === prefix || pathname.startsWith(`${prefix}/`),
          ) ?? false;

        return (
          <NavLink
            key={link.to}
            to={link.to}
            end={"end" in link ? link.end : false}
            onClick={onNavigate}
            className={({ isActive }) => {
              const active = isActive || prefixActive;
              return `flex items-center justify-between rounded-lg px-3 py-2.5 text-sm transition ${
                active
                  ? "bg-slate-900 font-medium text-white shadow-xs"
                  : "text-slate-600 hover:bg-slate-100 hover:text-slate-900"
              }`;
            }}
          >
            <span className="truncate">{link.label}</span>
          </NavLink>
        );
      })}
    </nav>
  );
}