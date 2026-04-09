import { createBrowserRouter } from "react-router-dom";

import { DashboardShell } from "@/layouts/dashboard-shell";
import { CustomersPage } from "@/pages/customers-page";
import { OrdersPage } from "@/pages/orders-page";
import { OverviewPage } from "@/pages/overview-page";
import { ProductsPage } from "@/pages/products-page";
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
      { path: "orders", element: <OrdersPage /> },
      { path: "products", element: <ProductsPage /> },
      { path: "customers", element: <CustomersPage /> },
      { path: "settings", element: <SettingsPage /> },
    ],
  },
]);
