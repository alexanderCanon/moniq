import { Button } from '@/components/ui/button'

function App() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-slate-50 px-4">
      <section className="w-full max-w-2xl rounded-xl border border-slate-200 bg-white p-10 shadow-sm">
        <h1 className="text-3xl font-semibold tracking-tight text-slate-900">
          MoniQ Panel de Gestion
        </h1>
        <p className="mt-3 text-slate-600">
          Base project ready with React, Vite, Tailwind CSS, and shadcn/ui setup.
        </p>
        <div className="mt-6">
          <Button>Continue</Button>
        </div>
      </section>
    </main>
  )
}

export default App
