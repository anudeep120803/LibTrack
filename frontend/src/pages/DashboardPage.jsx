
import { useEffect, useState } from 'react'

import {
  LibraryBig,
  LogOut,
  RefreshCw,
} from 'lucide-react'

import useAuth from '../hooks/useAuth'
import axiosClient from '../api/axiosClient'

const staffMetrics = [
  ['Book titles', 'totalBooks'],
  ['Physical copies', 'totalCopies'],
  ['Available copies', 'availableCopies'],
  ['Registered members', 'totalMembers'],
  ['Active loans', 'activeLoans'],
  ['Overdue loans', 'overdueLoans'],
]

const memberMetrics = [
  ['Total loans', 'totalLoans'],
  ['Currently borrowed', 'activeLoans'],
  ['Returned books', 'returnedLoans'],
  ['Overdue loans', 'overdueLoans'],
]

function DashboardPage() {
  const {
    user,
    logout,
    hasRole,
  } = useAuth()

  const isStaff = hasRole(
    'ADMIN',
    'LIBRARIAN'
  )

  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [refresh, setRefresh] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    async function loadDashboard() {
      setLoading(true)
      setError('')

      try {
        const endpoint = isStaff
          ? '/dashboard/staff'
          : '/dashboard/member'

        const response = await axiosClient.get(
          endpoint,
          {
            signal: controller.signal,
          }
        )

        if (!controller.signal.aborted) {
          setData(response.data)
        }
      } catch (error) {
        if (!controller.signal.aborted) {
          setData(null)

          setError(
            error.response?.data?.message ||
            'Unable to load dashboard statistics.'
          )
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      }
    }

    loadDashboard()

    return () => controller.abort()
  }, [isStaff, user.email, refresh])

  const metrics = isStaff
    ? staffMetrics
    : memberMetrics

  const roleName = hasRole('ADMIN')
    ? 'Administrator'
    : hasRole('LIBRARIAN')
      ? 'Librarian'
      : 'Member'

  return (
    <div className="min-h-screen bg-slate-50">

      <header className="bg-brand-900 text-white">

        <div className="mx-auto flex max-w-6xl
                        flex-wrap items-center
                        justify-between gap-4
                        px-6 py-4">

          <div className="flex items-center gap-3">

            <LibraryBig
              size={28}
              strokeWidth={1.7}
            />

            <div>
              <p className="text-lg font-semibold">
                LibTrack
              </p>

              <p className="text-xs text-slate-300">
                {roleName} workspace
              </p>
            </div>

          </div>

          <button
            type="button"
            onClick={logout}
            className="flex items-center gap-2
                       rounded-md border
                       border-brand-400
                       px-3 py-2 text-sm
                       hover:bg-brand-800"
          >
            <LogOut size={16} />

            Sign out
          </button>

        </div>

      </header>

      <main className="mx-auto max-w-6xl px-6 py-8">

        <div className="mb-7 flex flex-wrap
                        items-start justify-between
                        gap-4">

          <div>
            <h1 className="text-2xl font-semibold
                           text-brand-900">
              {isStaff
                ? 'Library overview'
                : 'My library account'
              }
            </h1>

            <p className="mt-1 text-sm text-slate-500">
              Signed in as {user.email}
            </p>
          </div>

          <button
            type="button"
            disabled={loading}
            onClick={() =>
              setRefresh((previous) => previous + 1)
            }
            className="inline-flex items-center gap-2
                       rounded-md border
                       border-slate-300 bg-white
                       px-3 py-2 text-sm
                       hover:bg-slate-100
                       disabled:opacity-50"
          >
            <RefreshCw
              size={15}
              className={loading ? 'animate-spin' : ''}
            />

            Refresh
          </button>

        </div>

        {loading && (
          <p role="status" className="text-slate-500">
            Loading dashboard...
          </p>
        )}

        {error && (
          <div
            role="alert"
            className="rounded-md border
                       border-red-200 bg-red-50
                       p-4 text-red-700"
          >
            {error}
          </div>
        )}

        {!loading && !error && data && (

          <>

            <div className="grid gap-4
                            sm:grid-cols-2
                            lg:grid-cols-3">

              {metrics.map(([label, key]) => (

                <article
                  key={key}
                  className="rounded-md border
                             border-slate-200
                             bg-white p-5"
                >

                  <p className="text-sm text-slate-500">
                    {label}
                  </p>

                  <p className={`mt-2 text-3xl
                                 font-semibold
                    ${
                      key === 'overdueLoans' &&
                      data[key] > 0
                        ? 'text-red-700'
                        : 'text-brand-900'
                    }`}
                  >
                    {data[key] ?? '—'}
                  </p>

                </article>

              ))}

            </div>

            {!isStaff && (
              <section className="mt-7 rounded-md
                                  border border-slate-200
                                  bg-white">

                <h2 className="border-b
                               border-slate-200
                               px-5 py-4 font-semibold">
                  Recent borrowing history
                </h2>

                {data.recentLoans?.length > 0 ? (

                  <div className="overflow-x-auto">

                    <table className="w-full text-left
                                      text-sm">

                      <thead className="bg-slate-50
                                        text-slate-500">

                        <tr>
                          <th className="px-5 py-3
                                         font-medium">
                            Book
                          </th>

                          <th className="px-5 py-3
                                         font-medium">
                            Copy code
                          </th>

                          <th className="px-5 py-3
                                         font-medium">
                            Due date
                          </th>

                          <th className="px-5 py-3
                                         font-medium">
                            Status
                          </th>
                        </tr>

                      </thead>

                      <tbody className="divide-y
                                        divide-slate-100">

                        {data.recentLoans.map((loan) => (

                          <tr key={loan.id}>

                            <td className="px-5 py-4
                                           font-medium">
                              {loan.bookTitle}
                            </td>

                            <td className="px-5 py-4">
                              {loan.copyCode}
                            </td>

                            <td className="px-5 py-4
                                           whitespace-nowrap">
                              {new Date(
                                loan.dueAt
                              ).toLocaleDateString(
                                'en-IN'
                              )}
                            </td>

                            <td className="px-5 py-4">

                              <span className={
                                loan.overdue
                                  ? 'text-red-700'
                                  : loan.status === 'RETURNED'
                                    ? 'text-emerald-700'
                                    : 'text-amber-700'
                              }>
                                {loan.overdue
                                  ? 'Overdue'
                                  : loan.status
                                }
                              </span>

                            </td>

                          </tr>

                        ))}

                      </tbody>

                    </table>

                  </div>

                ) : (

                  <p className="p-5 text-sm
                                text-slate-500">
                    You have no borrowing history yet.
                  </p>

                )}

              </section>
            )}

          </>
        )}

      </main>

    </div>
  )
}

export default DashboardPage
