import { LibraryBig } from 'lucide-react'

function AuthLayout({
  title,
  description,
  children,
  footer,
}) {
  return (
    <div className="flex min-h-screen flex-col bg-slate-50">

      <header className="bg-brand-900 text-white">

        <div className="mx-auto flex max-w-6xl
                        items-center gap-3 px-6 py-4">

          <LibraryBig size={28} strokeWidth={1.7} />

          <div>
            <p className="text-lg font-semibold">
              LibTrack
            </p>

            <p className="text-xs text-slate-300">
              Library Management System
            </p>
          </div>

        </div>

      </header>

      <main className="flex flex-1 items-center
                       justify-center px-5 py-12">

        <section className="w-full max-w-md rounded-lg
                            border border-slate-200
                            bg-white p-7 sm:p-9">

          <h1 className="text-2xl font-semibold
                         text-brand-900">
            {title}
          </h1>

          <p className="mb-7 mt-2 text-sm text-slate-500">
            {description}
          </p>

          {children}

          {footer && (
            <div className="mt-6 border-t
                            border-slate-200 pt-5
                            text-center text-sm">
              {footer}
            </div>
          )}

        </section>

      </main>

      <footer className="border-t border-slate-200
                         bg-white px-6 py-4 text-center
                         text-xs text-slate-500">

        LibTrack · Library Management System

      </footer>

    </div>
  )
}

export default AuthLayout