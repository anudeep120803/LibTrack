
import { useEffect, useState } from 'react'

import {
  Plus,
  RefreshCw,
  Search,
  BookOpen,
  Clock,
  CheckCircle2,
} from 'lucide-react'

import {
  getLoans,
  borrowBook,
  returnBook,
} from '../services/loanService'

import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import StatusMessage from '../components/StatusMessage'
import StatCard from '../components/StatCard'
import Pagination from '../components/Pagination'
import ConfirmDialog from '../components/ConfirmDialog'
import BorrowBookForm from '../components/BorrowBookForm'
import LoanTable from '../components/LoanTable'

const PAGE_SIZE = 10

function LoansPage() {
  const [loans, setLoans] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [refresh, setRefresh] = useState(0)

  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] =
    useState('ALL')

  const [page, setPage] = useState(0)

  const [formOpen, setFormOpen] = useState(false)
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState('')

  const [returningLoan, setReturningLoan] =
    useState(null)

  const [returning, setReturning] = useState(false)
  const [returnError, setReturnError] = useState('')

  useEffect(() => {
    const controller = new AbortController()

    getLoans(controller.signal)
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
            'Unable to retrieve loan records.'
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

  function reloadLoans() {
    setLoading(true)
    setError('')
    setRefresh((previous) => previous + 1)
  }

  function openForm() {
    setFormError('')
    setSuccess('')
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setFormError('')
  }

  async function handleBorrow(request) {
    if (saving) return

    setSaving(true)
    setFormError('')
    setSuccess('')

    try {
      const loan = await borrowBook(request)

      closeForm()

      setSuccess(
        `${loan.bookTitle} (${loan.copyCode}) issued to ` +
        `${loan.memberName} successfully.`
      )

      setPage(0)
      setSearch('')
      setStatusFilter('ALL')

      reloadLoans()
    } catch (error) {
      setFormError(
        error.response?.data?.message ||
        'Unable to issue the selected book.'
      )
    } finally {
      setSaving(false)
    }
  }

  function openReturnDialog(loan) {
    setReturningLoan(loan)
    setReturnError('')
    setSuccess('')
  }

  function closeReturnDialog() {
    setReturningLoan(null)
    setReturnError('')
  }

  async function handleReturn() {
    if (!returningLoan || returning) return

    setReturning(true)
    setReturnError('')

    try {
      const loan = await returnBook(returningLoan.id)

      setSuccess(
        `${loan.bookTitle} (${loan.copyCode}) ` +
        'returned successfully.'
      )

      closeReturnDialog()
      setPage(0)
      reloadLoans()
    } catch (error) {
      setReturnError(
        error.response?.data?.message ||
        'Unable to return the selected book.'
      )
    } finally {
      setReturning(false)
    }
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

  const normalizedSearch =
    search.trim().toLowerCase()

  const filteredLoans = loans
    .filter((loan) => {
      const searchableText = [
        loan.id,
        loan.memberId,
        loan.memberName,
        loan.bookTitle,
        loan.copyCode,
      ].join(' ').toLowerCase()

      const matchesSearch =
        searchableText.includes(normalizedSearch)

      const matchesStatus =
        statusFilter === 'ALL' ||
        (
          statusFilter === 'OVERDUE'
            ? loan.status === 'BORROWED' && loan.overdue
            : loan.status === statusFilter
        )

      return matchesSearch && matchesStatus
    })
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

  const busy = saving || returning

  return (
    <>
      <PageHeader
        title="Loans"
        description="Manage book issuing, returns and borrowing records."
        actions={
          <>
            <Button
              variant="secondary"
              onClick={reloadLoans}
              disabled={loading || busy || formOpen}
            >
              <RefreshCw
                size={16}
                className={loading ? 'animate-spin' : ''}
              />

              Refresh
            </Button>

            <Button
              onClick={openForm}
              disabled={busy || formOpen || loading}
            >
              <Plus size={17} />

              Issue book
            </Button>
          </>
        }
      />

      {success && (
        <div className="mb-5">
          <StatusMessage
            type="success"
            message={success}
          />
        </div>
      )}

      {formOpen && (
        <BorrowBookForm
          onSubmit={handleBorrow}
          onCancel={closeForm}
          saving={saving}
          error={formError}
        />
      )}

      {loading && (
        <StatusMessage message="Loading loan records..." />
      )}

      {error && (
        <StatusMessage
          type="error"
          message={error}
        />
      )}

      {!loading && !error && (
        <>
          <div className="mb-6 grid gap-4 sm:grid-cols-3">

            <StatCard
              label="Active loans"
              value={activeLoans}
              icon={BookOpen}
            />

            <StatCard
              label="Overdue loans"
              value={overdueLoans}
              icon={Clock}
              warning={overdueLoans > 0}
            />

            <StatCard
              label="Returned loans"
              value={returnedLoans}
              icon={CheckCircle2}
            />

          </div>

          <section className="rounded-md border
                              border-slate-200 bg-white">

            <div className="flex flex-wrap items-center
                            justify-between gap-3
                            border-b border-slate-200 p-4">

              <div className="relative w-full max-w-md">

                <Search
                  size={17}
                  className="absolute left-3 top-1/2
                             -translate-y-1/2
                             text-slate-400"
                />

                <input
                  type="search"
                  aria-label="Search loans"
                  value={search}
                  onChange={(event) => {
                    setSearch(event.target.value)
                    setPage(0)
                  }}
                  placeholder="Search member, book or copy code..."
                  className="w-full rounded-md border
                             border-slate-300 py-2.5
                             pl-9 pr-3 text-sm
                             focus:border-brand-500
                             focus:outline-none"
                />

              </div>

              <select
                aria-label="Filter loan status"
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
              onReturn={openReturnDialog}
              busy={busy || formOpen || Boolean(returningLoan)}
            />

            <Pagination
              page={currentPage}
              size={PAGE_SIZE}
              totalPages={totalPages}
              totalElements={filteredLoans.length}
              onPageChange={setPage}
              disabled={busy}
            />

          </section>

        </>
      )}

      {returningLoan && (
        <ConfirmDialog
          title="Return book"
          message={
            `Confirm the return of "${returningLoan.bookTitle}" ` +
            `(${returningLoan.copyCode}) borrowed by ` +
            `${returningLoan.memberName}? ` +
            'The physical copy will become available again.'
          }
          onConfirm={handleReturn}
          onCancel={closeReturnDialog}
          busy={returning}
          confirmLabel="Return book"
          busyLabel="Returning..."
          variant="primary"
          error={returnError}
        />
      )}

    </>
  )
}

export default LoansPage
