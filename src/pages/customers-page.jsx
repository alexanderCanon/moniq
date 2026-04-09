import { PageTemplate } from "@/components/common/page-template";

export function CustomersPage() {
  return (
    <PageTemplate
      eyebrow="Growth"
      title="Customers"
      description="Understand customer behavior, retention opportunities, and support history across segments."
      primaryAction="Create Segment"
      secondaryAction="Launch Campaign"
    />
  );
}
