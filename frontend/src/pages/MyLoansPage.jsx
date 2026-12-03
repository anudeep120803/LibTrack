
import { useEffect, useState } from 'react'

import {
  RefreshCw,
  BookOpen,
  Clock,
  CheckCircle2,
} from 'lucide-react'

import { getMyLoans } from '../services/loanService'

import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import StatCard from '../components/StatCard'
import StatusMessage from '../components/StatusMessage'
import Pagination from '../components/Pagination'
import LoanTable from '../components/LoanTable'

const PAGE_SIZE = 10

function MyLoansPage() {
  const [loans, setLoans] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [refresh, setRefresh] = useState(0)

  const [statusFilter, setStatusFilter] =
    useState('ALL')

  const [page, setPage] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    getMyLoans(controller.signal)
      .then((result) => {
        if (controller.signal.aborted) return

        if (!Array.isArray(result)) {
          throw new Error('Unexpected loan response.')
        }

        setLoans(result)
        setError('')
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setError(
            error.response?.data?.message ||
            error.message ||
            'Unable to retrieve your borrowing history.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [refresh])

  function handleRefresh() {
    setLoading(true)
    setError('')
    setRefresh((previous) => previous + 1)
  }

  const activeLoans = loans.filter(
    (loan) => loan.status === 'BORROWED'
  ).length

  const overdueLoans = loans.filter(
    (loan) =>
      loan.status === 'BORROWED' && loan.overdue
  ).length

  const returnedLoans = loans.filter(
    (loan) => loan.status === 'RETURNED'
  ).length

  const filteredLoans = loans
    .filter((loan) =>
      statusFilter === 'ALL' ||
      (
        statusFilter === 'OVERDUE'
          ? loan.status === 'BORROWED' && loan.overdue
          : loan.status === statusFilter
      )
    )
    .sort((first, second) =>
      new Date(second.borrowedAt).getTime() -
      new Date(first.borrowedAt).getTime() ||
      second.id - first.id
    )

  const totalPages = Math.ceil(
    filteredLoans.length / PAGE_SIZE
  )

  const currentPage = Math.min(
    page,
    Math.max(0, totalPages - 1)
  )

  const visibleLoans = filteredLoans.slice(
    currentPage * PAGE_SIZE,
    (currentPage + 1) * PAGE_SIZE
  )

  return (
    <>
      <PageHeader
        title="My loans"
        description="View your borrowed books, due dates and borrowing history."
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
          message="Loading your borrowing history..."
        />
      )}

      {error && (
        <StatusMessage
          type="error"
          message={error}
        />
      )}

      {!loading && !error && (
        <>
          {overdueLoans > 0 && (
            <div className="mb-5 rounded-md border
                            border-amber-200 bg-amber-50
                            p-4 text-sm text-amber-800">

              You have {overdueLoans} overdue
              {overdueLoans === 1 ? ' loan' : ' loans'}.
              Please return the outstanding books
              to the library.

            </div>
          )}

          <div className="mb-6 grid gap-4 sm:grid-cols-3">

            <StatCard
              label="Currently borrowed"
              value={activeLoans}
              icon={BookOpen}
            />

            <StatCard
              label="Overdue"
              value={overdueLoans}
              icon={Clock}
              warning={overdueLoans > 0}
            />

            <StatCard
              label="Returned books"
              value={returnedLoans}
              icon={CheckCircle2}
            />

          </div>

          <section className="rounded-md border
                              border-slate-200 bg-white">

            <div className="flex flex-wrap items-center
                            justify-between gap-3
                            border-b border-slate-200 p-4">

              <h2 className="font-semibold text-brand-900">
                Borrowing history
              </h2>

              <select
                aria-label="Filter borrowing history"
                value={statusFilter}
                onChange={(event) => {
                  setStatusFilter(event.target.value)
                  setPage(0)
                }}
                className="rounded-md border
                           border-slate-300 bg-white
                           px-3 py-2.5 text-sm"
              >

                <option value="ALL">All statuses</option>
                <option value="BORROWED">Active</option>
                <option value="OVERDUE">Overdue</option>
                <option value="RETURNED">Returned</option>

              </select>

            </div>

            <LoanTable
              loans={visibleLoans}
              showMember={false}
            />

            <Pagination
              page={currentPage}
              size={PAGE_SIZE}
              totalPages={totalPages}
              totalElements={filteredLoans.length}
              onPageChange={setPage}
            />

          </section>

          <p className="mt-4 text-xs text-slate-500">
            Contact the library staff to issue or return
            physical books.
          </p>

        </>
      )}

    </>
  )
}

export default MyLoansPage
