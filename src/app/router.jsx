import { createBrowserRouter } from "react-router-dom";
import { Navigate } from "react-router-dom";

import { DashboardShell } from "@/layouts/dashboard-shell";
import { CustomersPage } from "@/pages/customers-page";
import { OverviewPage } from "@/pages/overview-page";
import { ProductsPage } from "@/pages/products-page";
import { SalesPage } from "@/pages/sales-page";
import { SettingsPage } from "@/pages/settings-page";

/**
 * Main application router.
 * It maps dashboard sections into nested routes rendered inside DashboardShell.
 */
export const router = createBrowserRouter([
  {
    path: "/",
    element: <DashboardShell />,
    children: [
      { index: true, element: <OverviewPage /> },
      { path: "orders", element: <Navigate to="/sales" replace /> },
      { path: "sales", element: <SalesPage /> },
      { path: "products", element: <ProductsPage /> },
      { path: "customers", element: <CustomersPage /> },
      { path: "settings", element: <SettingsPage /> },
    ],
  },
]);
