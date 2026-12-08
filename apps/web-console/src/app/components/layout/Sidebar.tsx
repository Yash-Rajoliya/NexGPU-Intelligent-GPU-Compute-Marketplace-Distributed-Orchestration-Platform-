import { NavLink } from "react-router-dom";

const links = [
  { to: "/", label: "Dashboard", end: true },
  { to: "/workloads", label: "Workloads" },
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
  return (
    <nav aria-label="Main navigation" className="space-y-1 p-3">
      {links.map((link) => (
        <NavLink
          key={link.to}
          to={link.to}
          end={"end" in link ? link.end : false}
          onClick={onNavigate}
          className={({ isActive }) =>
            `block rounded-lg px-3 py-2.5 text-sm transition ${
              isActive
                ? "bg-slate-900 font-medium text-white"
                : "text-slate-600 hover:bg-slate-100 hover:text-slate-900"
            }`
          }
        >
          {link.label}
        </NavLink>
      ))}
    </nav>
  );
}