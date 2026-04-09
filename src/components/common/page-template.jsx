import { Button } from "@/components/ui/button";

/**
 * Reusable scaffold for section pages while feature modules are still in progress.
 */
export function PageTemplate({
  eyebrow,
  title,
  description,
  primaryAction,
  secondaryAction,
}) {
  return (
    <section className="mx-auto flex w-full max-w-5xl flex-col gap-6">
      <header className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
        <p className="text-xs font-medium uppercase tracking-[0.16em] text-slate-500">
          {eyebrow}
        </p>
        <h1 className="mt-2 text-2xl font-semibold tracking-tight text-slate-900">{title}</h1>
        <p className="mt-2 max-w-3xl text-sm text-slate-600">{description}</p>

        <div className="mt-5 flex flex-wrap gap-2">
          {primaryAction ? <Button>{primaryAction}</Button> : null}
          {secondaryAction ? (
            <Button variant="outline">{secondaryAction}</Button>
          ) : null}
        </div>
      </header>

      <article className="rounded-xl border border-dashed border-slate-300 bg-white p-6">
        <p className="text-sm leading-relaxed text-slate-600">
          This module is ready for feature implementation. Add charts, filters,
          and transactional flows based on product priorities.
        </p>
      </article>
    </section>
  );
}
