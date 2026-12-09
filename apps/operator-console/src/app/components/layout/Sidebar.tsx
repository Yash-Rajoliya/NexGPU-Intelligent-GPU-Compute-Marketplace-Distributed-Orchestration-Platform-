import { NavLink } from "react-router-dom";

const items = [
  { to: "/", label: "Dashboard", end: true },
  { to: "/metrics", label: "Metrics" },
  { to: "/services", label: "Services" },
  { to: "/providers", label: "Providers" },
  { to: "/clusters", label: "Clusters" },
  { to: "/gpus", label: "GPUs" },
  { to: "/workloads", label: "Workloads" },
  { to: "/incidents", label: "Incidents" },
  { to: "/audit-logs", label: "Audit logs" },
  { to: "/settings", label: "Settings" },
];

export function Sidebar() {
  return (
    <nav
      aria-label="Operator navigation"
      className="flex flex-wrap content-start gap-2 md:flex-col"
    >
      {items.map((item) => (
        <NavLink
          key={item.to}
          to={item.to}
          end={"end" in item ? item.end : false}
          className={({ isActive }) =>
            `rounded-lg px-3 py-2 text-sm ${
              isActive
                ? "bg-blue-700 text-white"
                : "bg-white text-slate-700 hover:bg-slate-200"
            }`
          }
        >
          {item.label}
        </NavLink>
      ))}
    </nav>
  );
}