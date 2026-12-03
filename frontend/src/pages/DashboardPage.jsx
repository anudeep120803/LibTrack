import { useEffect, useState } from 'react'

import {
  BookOpen,
  Layers,
  CheckCircle2,
  Users,
  ArrowLeftRight,
  Clock,
  RefreshCw,
  Undo2,
  ClipboardList,
} from 'lucide-react'

import useAuth from '../hooks/useAuth'

import {
  getStaffDashboard,
  getMemberDashboard,
} from '../services/dashboardService'

import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import StatCard from '../components/StatCard'
import StatusMessage from '../components/StatusMessage'
import LoanHistoryTable from '../components/LoanHistoryTable'

const staffMetrics = [
  {
    label: 'Book titles',
    key: 'totalBooks',
    icon: BookOpen,
  },
  {
    label: 'Physical copies',
    key: 'totalCopies',
    icon: Layers,
  },
  {
    label: 'Available copies',
    key: 'availableCopies',
    icon: CheckCircle2,
  },
  {
    label: 'Registered members',
    key: 'totalMembers',
    icon: Users,
  },
  {
    label: 'Active loans',
    key: 'activeLoans',
    icon: ArrowLeftRight,
  },
  {
    label: 'Overdue loans',
    key: 'overdueLoans',
    icon: Clock,
  },
]

const memberMetrics = [
  {
    label: 'Total loans',
    key: 'totalLoans',
    icon: ClipboardList,
  },
  {
    label: 'Currently borrowed',
    key: 'activeLoans',
    icon: BookOpen,
  },
  {
    label: 'Returned books',
    key: 'returnedLoans',
    icon: Undo2,
  },
  {
    label: 'Overdue loans',
    key: 'overdueLoans',
    icon: Clock,
  },
]

function DashboardPage() {
  const { user, hasRole } = useAuth()

  const isStaff = hasRole('ADMIN', 'LIBRARIAN')

  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [refresh, setRefresh] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    const request = isStaff
      ? getStaffDashboard
      : getMemberDashboard

    request(controller.signal)
      .then((result) => {
        if (!controller.signal.aborted) {
          setData(result)
          setError('')
        }
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setData(null)

          setError(
            error.response?.data?.message ||
            'Unable to load dashboard statistics.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [isStaff, user.email, refresh])

  function handleRefresh() {
    setLoading(true)
    setError('')
    setRefresh((previous) => previous + 1)
  }

  const metrics = isStaff
    ? staffMetrics
    : memberMetrics

  const inventory = data && isStaff
    ? [
        {
          label: 'Available',
          value: data.availableCopies,
          color: 'bg-emerald-600',
        },
        {
          label: 'Borrowed',
          value: data.borrowedCopies,
          color: 'bg-brand-500',
        },
        {
          label: 'Maintenance',
          value: data.maintenanceCopies,
          color: 'bg-amber-500',
        },
        {
          label: 'Lost',
          value: data.lostCopies,
          color: 'bg-red-600',
        },
      ]
    : []

  return (
    <>
      <PageHeader
        title={
          isStaff
            ? 'Library overview'
            : 'My library account'
        }
        description={
          isStaff
            ? 'Monitor library inventory and circulation.'
            : 'Track your borrowing activity and due dates.'
        }
        actions={
          <Button
            variant="secondary"
            onClick={handleRefresh}
            disabled={loading}
          >
            <RefreshCw
              size={16}
              className={loading ? 'animate-spin' : ''}
            />

            Refresh
          </Button>
        }
      />

      {loading && (
        <StatusMessage
          message="Loading dashboard..."
        />
      )}

      {error && (
        <StatusMessage
          type="error"
          message={error}
        />
      )}

      {!loading && !error && data && (
        <>
          <div className={`grid gap-4 sm:grid-cols-2
            ${
              isStaff
                ? 'xl:grid-cols-3'
                : 'xl:grid-cols-4'
            }`}
          >
            {metrics.map((metric) => (
              <StatCard
                key={metric.key}
                label={metric.label}
                value={data[metric.key]}
                icon={metric.icon}
                warning={
                  metric.key === 'overdueLoans' &&
                  data[metric.key] > 0
                }
              />
            ))}
          </div>

          {isStaff ? (
            <div className="mt-6 grid gap-5
                            xl:grid-cols-2">

              {/* Inventory summary */}

              <section className="rounded-md border
                                  border-slate-200 bg-white">

                <div className="border-b border-slate-200
                                px-5 py-4">
                  <h2 className="font-semibold">
                    Inventory status
                  </h2>

                  <p className="mt-1 text-xs text-slate-500">
                    Distribution of physical book copies
                  </p>
                </div>

                <div className="space-y-5 p-5">

                  {inventory.map((item) => {
                    const percentage = data.totalCopies > 0
                      ? (item.value / data.totalCopies) * 100
                      : 0

                    return (
                      <div key={item.label}>

                        <div className="mb-2 flex
                                        justify-between text-sm">
                          <span className="text-slate-600">
                            {item.label}
                          </span>

                          <span className="font-medium tabular-nums">
                            {item.value}
                          </span>
                        </div>

                        <div className="h-2 overflow-hidden
                                        rounded-sm bg-slate-100">

                          <div
                            className={`h-full rounded-sm
                              ${item.color}`}
                            style={{
                              width: `${percentage}%`,
                            }}
                          />

                        </div>

                      </div>
                    )
                  })}

                </div>

              </section>

              {/* Library summary */}

              <section className="rounded-md border
                                  border-slate-200 bg-white">

                <div className="border-b border-slate-200
                                px-5 py-4">

                  <h2 className="font-semibold">
                    Library summary
                  </h2>

                  <p className="mt-1 text-xs text-slate-500">
                    Catalog and membership information
                  </p>

                </div>

                <dl className="divide-y divide-slate-100 px-5">

                  {[
                    ['Authors', data.totalAuthors],
                    ['Categories', data.totalCategories],
                    ['Enabled members', data.enabledMembers],
                    ['Total loans', data.totalLoans],
                    ['Returned loans', data.returnedLoans],
                  ].map(([label, value]) => (
                    <div
                      key={label}
                      className="flex items-center
                                 justify-between py-4"
                    >
                      <dt className="text-slate-500">
                        {label}
                      </dt>

                      <dd className="font-semibold tabular-nums">
                        {value ?? '—'}
                      </dd>
                    </div>
                  ))}

                </dl>

              </section>

            </div>
          ) : (
            <div className="mt-6">
              <LoanHistoryTable
                loans={data.recentLoans}
              />
            </div>
          )}

        </>
      )}
    </>
  )
}

export default DashboardPage