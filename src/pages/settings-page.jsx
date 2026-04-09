import { useEffect, useState } from "react";

import { RequestState } from "@/components/common/request-state";
import { ApiError } from "@/lib/api-client";
import { formatDateTime } from "@/lib/formatters";
import { getSettingsProfile } from "@/services/moniq-api";

function getErrorMessage(error) {
  if (error instanceof ApiError) {
    return `${error.message} (${error.code})`;
  }

  return "Unexpected error while loading settings.";
}

export function SettingsPage() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const controller = new AbortController();

    async function loadProfile() {
      setLoading(true);
      setError("");

      try {
        const result = await getSettingsProfile(controller.signal);
        setProfile(result);
      } catch (requestError) {
        if (requestError.name !== "AbortError") {
          setError(getErrorMessage(requestError));
        }
      } finally {
        setLoading(false);
      }
    }

    loadProfile();
    return () => controller.abort();
  }, []);

  return (
    <section className="mx-auto flex w-full max-w-5xl flex-col gap-4">
      <header className="rounded-xl border border-slate-200 bg-white p-5">
        <p className="text-xs font-medium uppercase tracking-[0.14em] text-slate-500">
          Administration
        </p>
        <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">Settings</h1>
        <p className="mt-2 text-sm text-slate-600">Workspace profile from the backend source of truth.</p>
      </header>

      <RequestState
        loading={loading}
        error={error}
        isEmpty={!profile}
        emptyTitle="No profile data"
        emptyDescription="Workspace profile is not available."
      >
        <article className="rounded-xl border border-slate-200 bg-white p-4 text-sm text-slate-700">
          <p>
            <span className="font-semibold text-slate-900">Workspace:</span> {profile?.name}
          </p>
          <p>
            <span className="font-semibold text-slate-900">Category:</span> {profile?.category}
          </p>
          <p>
            <span className="font-semibold text-slate-900">Timezone:</span> {profile?.timezone}
          </p>
          <p>
            <span className="font-semibold text-slate-900">Currency:</span> {profile?.currency}
          </p>
          <p>
            <span className="font-semibold text-slate-900">Locale:</span> {profile?.locale}
          </p>
          <p>
            <span className="font-semibold text-slate-900">Created at:</span>{" "}
            {formatDateTime(profile?.createdAt)}
          </p>
        </article>
      </RequestState>
    </section>
  );
}
