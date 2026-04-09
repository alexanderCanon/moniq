import { PageTemplate } from "@/components/common/page-template";

export function ProductsPage() {
  return (
    <PageTemplate
      eyebrow="Catalog"
      title="Products"
      description="Manage product records, pricing policies, and inventory synchronization for every sales channel."
      primaryAction="Add Product"
      secondaryAction="Update Pricing Rules"
    />
  );
}
