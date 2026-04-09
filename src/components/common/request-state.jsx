/**
 * Unified request state renderer.
 */
export function RequestState({
  loading,
  error,
  isEmpty,
  emptyTitle = "No data",
  emptyDescription = "There is no data available yet.",
  children,
}) {
  if (loading) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white p-4 text-sm text-slate-600">
        Loading data...
      </div>
    );
  }

  if (error) {
    return (
      <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">
        <p className="font-semibold">Request failed</p>
        <p>{error}</p>
      </div>
    );
  }

  if (isEmpty) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white p-4 text-sm text-slate-600">
        <p className="font-semibold text-slate-900">{emptyTitle}</p>
        <p>{emptyDescription}</p>
      </div>
    );
  }

  return children;
}
