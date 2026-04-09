import { useEffect, useState } from "react";

import { RequestState } from "@/components/common/request-state";
import { formatCurrency, formatDateTime } from "@/lib/formatters";
import { ApiError } from "@/lib/api-client";
import { getOverviewSummary } from "@/services/moniq-api";

function getErrorMessage(error) {
  if (error instanceof ApiError) {
    return `${error.message} (${error.code})`;
  }

  return "Unexpected error while loading overview summary.";
}

export function OverviewPage() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const controller = new AbortController();

    async function loadSummary() {
      setLoading(true);
      setError("");

      try {
        const result = await getOverviewSummary(controller.signal);
        setSummary(result);
      } catch (requestError) {
        if (requestError.name !== "AbortError") {
          setError(getErrorMessage(requestError));
        }
      } finally {
        setLoading(false);
      }
    }

    loadSummary();
    return () => controller.abort();
  }, []);

  return (
    <section className="mx-auto flex w-full max-w-6xl flex-col gap-4">
      <header className="rounded-xl border border-slate-200 bg-white p-5">
        <p className="text-xs font-medium uppercase tracking-[0.14em] text-slate-500">
          Dashboard
        </p>
        <h1 className="mt-1 text-2xl font-semibold tracking-tight text-slate-900">Overview</h1>
        <p className="mt-2 text-sm text-slate-600">
          Real-time summary from backend metrics and alerts.
        </p>
      </header>

      <RequestState
        loading={loading}
        error={error}
        isEmpty={!summary || summary.cards.length === 0}
        emptyTitle="No dashboard cards yet"
        emptyDescription="Create products, customers, and sales to populate your operational summary."
      >
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {summary?.cards.map((card) => (
            <article key={card.key} className="rounded-xl border border-slate-200 bg-white p-4">
              <p className="text-xs uppercase tracking-[0.14em] text-slate-500">{card.label}</p>
              <p className="mt-2 text-2xl font-semibold text-slate-900">
                {card.key === "revenue" ? formatCurrency(card.value) : card.value.toLocaleString()}
              </p>
            </article>
          ))}
        </div>

        <div className="rounded-xl border border-slate-200 bg-white p-4 text-sm text-slate-600">
          <p>
            Open alerts: <span className="font-semibold text-slate-900">{summary?.openAlerts ?? 0}</span>
          </p>
          <p>Generated at: {formatDateTime(summary?.generatedAt)}</p>
        </div>
      </RequestState>
    </section>
  );
}
