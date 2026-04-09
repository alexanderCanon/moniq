import { Outlet } from "react-router-dom";

import { AppSidebar } from "@/components/navigation/app-sidebar";
import { Topbar } from "@/components/navigation/topbar";

/**
 * Root dashboard layout.
 * It keeps structural UI fixed while feature pages swap in the content area.
 */
export function DashboardShell() {
  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <div className="mx-auto grid min-h-screen max-w-screen-2xl grid-cols-1 md:grid-cols-[260px_1fr]">
        <AppSidebar />
        <div className="flex min-h-screen flex-col">
          <Topbar />
          <main className="flex-1 p-4 sm:p-6 lg:p-8">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
