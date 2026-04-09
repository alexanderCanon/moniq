import { Menu, Bell } from "lucide-react";
import { useLocation } from "react-router-dom";

import { navigationItems } from "@/app/navigation";
import { Button } from "@/components/ui/button";

function resolveCurrentSection(pathname) {
  const section = navigationItems.find((item) =>
    item.path === "/" ? pathname === "/" : pathname.startsWith(item.path)
  );

  return section ?? navigationItems[0];
}

/**
 * Top contextual bar with current section title and quick actions.
 */
export function Topbar() {
  const { pathname } = useLocation();
  const section = resolveCurrentSection(pathname);

  return (
    <header className="sticky top-0 z-10 border-b border-slate-200/80 bg-white/90 backdrop-blur">
      <div className="flex items-center justify-between gap-4 px-4 py-3 sm:px-6 lg:px-8">
        <div>
          <p className="text-xs font-medium uppercase tracking-[0.16em] text-slate-500">
            Workspace
          </p>
          <h2 className="text-lg font-semibold tracking-tight text-slate-900">
            {section.label}
          </h2>
          <p className="hidden text-sm text-slate-600 sm:block">{section.description}</p>
        </div>

        <div className="flex items-center gap-2">
          <Button variant="outline" size="icon-sm" className="md:hidden" aria-label="Open navigation">
            <Menu className="size-4" />
          </Button>
          <Button variant="outline" size="icon-sm" aria-label="Open notifications">
            <Bell className="size-4" />
          </Button>
        </div>
      </div>
    </header>
  );
}
