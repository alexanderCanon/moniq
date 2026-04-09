import {
  LayoutDashboard,
  PackageSearch,
  ShoppingCart,
  Users,
  Settings,
} from "lucide-react";

/**
 * Central navigation model used by the sidebar and route metadata.
 */
export const navigationItems = [
  {
    label: "Overview",
    path: "/",
    icon: LayoutDashboard,
    description: "Business health, revenue snapshots, and alerts.",
  },
  {
    label: "Orders",
    path: "/orders",
    icon: ShoppingCart,
    description: "Order pipeline, fulfillment status, and incidents.",
  },
  {
    label: "Products",
    path: "/products",
    icon: PackageSearch,
    description: "Catalog management, pricing, and stock control.",
  },
  {
    label: "Customers",
    path: "/customers",
    icon: Users,
    description: "Buyer segments, retention, and support context.",
  },
  {
    label: "Settings",
    path: "/settings",
    icon: Settings,
    description: "Workspace preferences, permissions, and integrations.",
  },
];
