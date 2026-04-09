import { useEffect, useState } from "react";

import { PageTemplate } from "@/components/common/page-template";
import { getOverviewSummary } from "@/services/moniq-api";

export function OverviewPage() {
  const [summary, setSummary] = useState(null);

  useEffect(() => {
    const controller = new AbortController();

    getOverviewSummary(controller.signal)
      .then(setSummary)
      .catch(() => setSummary(null));

    return () => controller.abort();
  }, []);

  return (
    <PageTemplate
      eyebrow="Executive Summary"
      title="Overview"
      description={
        summary
          ? `Track high-level KPIs with ${summary.cards.length} active metric cards and ${summary.openAlerts} open alerts.`
          : "Track high-level KPIs, conversion trends, and operational alerts to make rapid business decisions."
      }
      primaryAction="Create Report"
      secondaryAction="Export Snapshot"
    />
  );
}
