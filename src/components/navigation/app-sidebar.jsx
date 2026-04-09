import { NavLink } from "react-router-dom";

import { navigationItems } from "@/app/navigation";

function getNavItemClasses({ isActive }) {
  return [
    "flex items-start gap-3 rounded-lg px-3 py-2.5 text-sm transition-colors",
    isActive
      ? "bg-slate-900 text-white"
      : "text-slate-600 hover:bg-white hover:text-slate-900",
  ].join(" ");
}

/**
 * Main left navigation for dashboard sections.
 */
export function AppSidebar() {
  return (
    <aside className="hidden border-r border-slate-200 bg-slate-100/70 p-6 md:block">
      <div className="mb-8">
        <p className="text-xs font-medium uppercase tracking-[0.18em] text-slate-500">
          MoniQ
        </p>
        <h1 className="mt-2 text-2xl font-semibold tracking-tight text-slate-900">
          Management Panel
        </h1>
      </div>

      <nav className="space-y-1.5">
        {navigationItems.map((item) => {
          const IconComponent = item.icon;

          return (
            <NavLink
              key={item.path}
              to={item.path}
              end={item.path === "/"}
              className={getNavItemClasses}
            >
              <IconComponent className="mt-0.5 size-4 shrink-0" />
              <span>{item.label}</span>
            </NavLink>
          );
        })}
      </nav>
    </aside>
  );
}
