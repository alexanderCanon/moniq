import { PageTemplate } from "@/components/common/page-template";

export function SettingsPage() {
  return (
    <PageTemplate
      eyebrow="Administration"
      title="Settings"
      description="Control workspace configuration, security permissions, and external service integrations."
      primaryAction="Save Preferences"
      secondaryAction="Audit Access"
    />
  );
}
