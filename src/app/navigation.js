import {
  LayoutDashboard,
  PackageSearch,
  ReceiptText,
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
    label: "Sales",
    path: "/sales",
    icon: ReceiptText,
    description: "Sales pipeline, payment review, and approval flow.",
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
