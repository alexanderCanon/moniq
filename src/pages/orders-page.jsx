import { PageTemplate } from "@/components/common/page-template";

export function OrdersPage() {
  return (
    <PageTemplate
      eyebrow="Operations"
      title="Orders"
      description="Monitor order lifecycle stages, detect bottlenecks, and coordinate fulfillment actions."
      primaryAction="Create Order"
      secondaryAction="Review Exceptions"
    />
  );
}
