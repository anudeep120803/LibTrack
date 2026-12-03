
import { useEffect, useState } from 'react'

import {
  Plus,
  RefreshCw,
  Search,
  Layers,
  CheckCircle2,
  BookOpen,
  Wrench,
  CircleAlert,
} from 'lucide-react'

import {
  getInventoryBooks,
  getBookCopies,
  createBookCopy,
} from '../services/inventoryService'

import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import StatusMessage from '../components/StatusMessage'
import StatCard from '../components/StatCard'
import Pagination from '../components/Pagination'
import CopyStatus from '../components/CopyStatus'
import BookCopyForm from '../components/BookCopyForm'

const PAGE_SIZE = 10

function formatDate(value) {
  if (!value) {
    return '—'
  }

  return new Date(value).toLocaleDateString(
    'en-IN',
    {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
    }
  )
}

function InventoryPage() {
  const [books, setBooks] = useState([])
  const [copies, setCopies] = useState([])

  const [selectedBookId, setSelectedBookId] =
    useState('')

  const [booksLoading, setBooksLoading] =
    useState(true)

  const [copiesLoading, setCopiesLoading] =
    useState(false)

  const [booksError, setBooksError] =
    useState('')

  const [copiesError, setCopiesError] =
    useState('')

  const [success, setSuccess] = useState('')

  const [booksRefresh, setBooksRefresh] =
    useState(0)

  const [copiesRefresh, setCopiesRefresh] =
    useState(0)

  const [formOpen, setFormOpen] =
    useState(false)

  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState('')

  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] =
    useState('ALL')

  const [page, setPage] = useState(0)

  // Retrieve the book catalog
  useEffect(() => {
    const controller = new AbortController()

    getInventoryBooks(controller.signal)
      .then((result) => {
        if (controller.signal.aborted) {
          return
        }

        if (!Array.isArray(result)) {
          throw new Error(
            'Unexpected book catalog response.'
          )
        }

        setBooks(
          [...result].sort((first, second) =>
            first.title.localeCompare(second.title)
          )
        )

        setBooksError('')
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setBooksError(
            error.response?.data?.message ||
            error.message ||
            'Unable to load the book catalog.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setBooksLoading(false)
        }
      })

    return () => controller.abort()
  }, [booksRefresh])

  // Retrieve copies belonging to the selected book
  useEffect(() => {
    if (!selectedBookId) {
      return
    }

    const controller = new AbortController()

    getBookCopies(
      selectedBookId,
      controller.signal
    )
      .then((result) => {
        if (controller.signal.aborted) {
          return
        }

        if (!Array.isArray(result)) {
          throw new Error(
            'Unexpected inventory response.'
          )
        }

        setCopies(result)
        setCopiesError('')
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setCopies([])

          setCopiesError(
            error.response?.data?.message ||
            error.message ||
            'Unable to retrieve physical copies.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setCopiesLoading(false)
        }
      })

    return () => controller.abort()
  }, [selectedBookId, copiesRefresh])

  const selectedBook = books.find(
    (book) => String(book.id) === selectedBookId
  )

  function handleBookChange(event) {
    const id = event.target.value

    setSelectedBookId(id)
    setCopies([])
    setCopiesError('')
    setSuccess('')
    setSearch('')
    setStatusFilter('ALL')
    setPage(0)
    setFormOpen(false)
    setFormError('')
    setCopiesLoading(Boolean(id))
  }

  function refreshCopies() {
    if (!selectedBookId) {
      return
    }

    setCopiesLoading(true)
    setCopiesError('')
    setCopiesRefresh((previous) => previous + 1)
  }

  function handleRefresh() {
    setBooksLoading(true)
    setBooksError('')
    setSuccess('')
    setBooksRefresh((previous) => previous + 1)

    refreshCopies()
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

  async function handleCreateCopy(request) {
    if (saving) {
      return
    }

    setSaving(true)
    setFormError('')
    setSuccess('')

    try {
      await createBookCopy(request)

      closeForm()

      setSuccess(
        `Physical copy ${request.copyCode} added successfully.`
      )

      setPage(0)
      setSearch('')
      setStatusFilter('ALL')

      refreshCopies()
    } catch (error) {
      setFormError(
        error.response?.data?.message ||
        'Unable to add physical copy.'
      )
    } finally {
      setSaving(false)
    }
  }

  // Calculate inventory statistics from the copy list
  const statistics = {
    total: copies.length,

    available: copies.filter(
      (copy) => copy.status === 'AVAILABLE'
    ).length,

    borrowed: copies.filter(
      (copy) => copy.status === 'BORROWED'
    ).length,

    maintenance: copies.filter(
      (copy) => copy.status === 'MAINTENANCE'
    ).length,

    lost: copies.filter(
      (copy) => copy.status === 'LOST'
    ).length,
  }

  const metrics = [
    {
      label: 'Total copies',
      value: statistics.total,
      icon: Layers,
    },
    {
      label: 'Available',
      value: statistics.available,
      icon: CheckCircle2,
    },
    {
      label: 'Borrowed',
      value: statistics.borrowed,
      icon: BookOpen,
    },
    {
      label: 'Maintenance',
      value: statistics.maintenance,
      icon: Wrench,
    },
    {
      label: 'Lost',
      value: statistics.lost,
      icon: CircleAlert,
      warning: statistics.lost > 0,
    },
  ]

  // Filter the physical copy list
  const normalizedSearch =
    search.trim().toLowerCase()

  const filteredCopies = copies
    .filter((copy) => {
      const matchesSearch =
        copy.copyCode
          .toLowerCase()
          .includes(normalizedSearch) ||
        String(copy.id).includes(normalizedSearch)

      const matchesStatus =
        statusFilter === 'ALL' ||
        copy.status === statusFilter

      return matchesSearch && matchesStatus
    })
    .sort((first, second) =>
      first.copyCode.localeCompare(second.copyCode)
    )

  const totalPages = Math.ceil(
    filteredCopies.length / PAGE_SIZE
  )

  const currentPage = Math.min(
    page,
    Math.max(0, totalPages - 1)
  )

  const visibleCopies = filteredCopies.slice(
    currentPage * PAGE_SIZE,
    (currentPage + 1) * PAGE_SIZE
  )

  return (
    <>
      <PageHeader
        title="Inventory"
        description="Manage physical book copies and monitor availability."
        actions={
          <>
            <Button
              variant="secondary"
              onClick={handleRefresh}
              disabled={
                booksLoading ||
                copiesLoading ||
                saving
              }
            >
              <RefreshCw
                size={16}
                className={
                  booksLoading || copiesLoading
                    ? 'animate-spin'
                    : ''
                }
              />

              Refresh
            </Button>

            <Button
              onClick={openForm}
              disabled={
                !selectedBook ||
                booksLoading ||
                copiesLoading ||
                saving ||
                formOpen ||
                Boolean(booksError || copiesError)
              }
            >
              <Plus size={17} />

              Add copy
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

      {booksLoading && (
        <StatusMessage
          message="Loading book catalog..."
        />
      )}

      {booksError && (
        <StatusMessage
          type="error"
          message={booksError}
        />
      )}

      {!booksLoading && !booksError && (
        <>
          {/* Book selection */}

          <section className="mb-5 rounded-md
                              border border-slate-200
                              bg-white p-5">

            <label
              htmlFor="inventory-book"
              className="mb-2 block text-sm
                         font-medium text-slate-700"
            >
              Select book
            </label>

            <select
              id="inventory-book"
              value={selectedBookId}
              onChange={handleBookChange}
              disabled={saving || formOpen}
              className="w-full max-w-xl rounded-md
                         border border-slate-300
                         bg-white px-3 py-2.5
                         text-sm focus:border-brand-500
                         focus:outline-none"
            >

              <option value="">
                Choose a book...
              </option>

              {books.map((book) => (
                <option
                  key={book.id}
                  value={book.id}
                >
                  {book.title} — {book.isbn}
                </option>
              ))}

            </select>

            {selectedBook && (
              <p className="mt-2 text-xs
                            text-slate-500">
                ISBN: {selectedBook.isbn}
              </p>
            )}

          </section>

          {!selectedBook && (
            <section className="rounded-md border
                                border-slate-200
                                bg-white px-5 py-12
                                text-center">

              <Layers
                size={32}
                strokeWidth={1.5}
                className="mx-auto mb-3 text-slate-400"
              />

              <h2 className="font-medium text-slate-700">
                Select a book to view its inventory
              </h2>

              <p className="mt-2 text-sm text-slate-500">
                Physical copies and availability
                will appear here.
              </p>

            </section>
          )}

          {selectedBook && formOpen && (
            <BookCopyForm
              key={selectedBook.id}
              book={selectedBook}
              onSubmit={handleCreateCopy}
              onCancel={closeForm}
              saving={saving}
              error={formError}
            />
          )}

          {copiesLoading && selectedBook && (
            <StatusMessage
              message="Loading physical copies..."
            />
          )}

          {copiesError && selectedBook && (
            <StatusMessage
              type="error"
              message={copiesError}
            />
          )}

          {selectedBook &&
            !copiesLoading &&
            !copiesError && (
            <>
              <div className="mb-5">
                <h2 className="text-lg font-semibold
                               text-brand-900">
                  {selectedBook.title}
                </h2>

                <p className="mt-1 text-sm
                              text-slate-500">
                  Physical inventory overview
                </p>
              </div>

              {/* Inventory statistics */}

              <div className="mb-6 grid grid-cols-2
                              gap-4 sm:grid-cols-3
                              xl:grid-cols-5">

                {metrics.map((metric) => (
                  <StatCard
                    key={metric.label}
                    label={metric.label}
                    value={metric.value}
                    icon={metric.icon}
                    warning={metric.warning}
                  />
                ))}

              </div>

              {/* Physical copies table */}

              <section className="rounded-md border
                                  border-slate-200
                                  bg-white">

                <div className="border-b
                                border-slate-200
                                px-5 py-4">
                  <h2 className="font-semibold
                                 text-brand-900">
                    Physical copies
                  </h2>
                </div>

                <div className="flex flex-wrap
                                items-center
                                justify-between gap-3
                                border-b
                                border-slate-200 p-4">

                  <div className="relative
                                  w-full max-w-md">

                    <Search
                      size={17}
                      className="absolute left-3
                                 top-1/2
                                 -translate-y-1/2
                                 text-slate-400"
                    />

                    <input
                      type="search"
                      aria-label="Search physical copies"
                      placeholder="Search copy code or ID..."
                      value={search}
                      onChange={(event) => {
                        setSearch(event.target.value)
                        setPage(0)
                      }}
                      className="w-full rounded-md
                                 border border-slate-300
                                 py-2.5 pl-9 pr-3
                                 text-sm
                                 focus:border-brand-500
                                 focus:outline-none"
                    />

                  </div>

                  <select
                    aria-label="Filter copy status"
                    value={statusFilter}
                    onChange={(event) => {
                      setStatusFilter(event.target.value)
                      setPage(0)
                    }}
                    className="rounded-md border
                               border-slate-300
                               bg-white px-3 py-2.5
                               text-sm text-slate-600"
                  >
                    <option value="ALL">
                      All statuses
                    </option>

                    <option value="AVAILABLE">
                      Available
                    </option>

                    <option value="BORROWED">
                      Borrowed
                    </option>

                    <option value="MAINTENANCE">
                      Maintenance
                    </option>

                    <option value="LOST">
                      Lost
                    </option>
                  </select>

                </div>

                {visibleCopies.length === 0 ? (
                  <div className="p-4">
                    <StatusMessage
                      type="empty"
                      message={
                        copies.length === 0
                          ? 'No physical copies registered for this book.'
                          : 'No copies match your filters.'
                      }
                    />
                  </div>
                ) : (
                  <div className="overflow-x-auto">

                    <table className="w-full
                                      text-left text-sm">

                      <thead className="border-b
                                        border-slate-200
                                        bg-slate-50
                                        text-slate-500">

                        <tr>
                          {[
                            'Copy ID',
                            'Copy code',
                            'Book title',
                            'Status',
                            'Created date',
                          ].map((heading) => (
                            <th
                              key={heading}
                              scope="col"
                              className="whitespace-nowrap
                                         px-5 py-3
                                         font-medium"
                            >
                              {heading}
                            </th>
                          ))}
                        </tr>

                      </thead>

                      <tbody className="divide-y
                                        divide-slate-100">

                        {visibleCopies.map((copy) => (
                          <tr
                            key={copy.id}
                            className="hover:bg-slate-50"
                          >

                            <td className="px-5 py-4
                                           tabular-nums
                                           text-slate-500">
                              #{copy.id}
                            </td>

                            <td className="whitespace-nowrap
                                           px-5 py-4
                                           font-medium
                                           text-brand-900">
                              {copy.copyCode}
                            </td>

                            <td className="min-w-44
                                           px-5 py-4
                                           text-slate-600">
                              {copy.bookTitle}
                            </td>

                            <td className="px-5 py-4">
                              <CopyStatus
                                status={copy.status}
                              />
                            </td>

                            <td className="whitespace-nowrap
                                           px-5 py-4
                                           text-slate-500">
                              {formatDate(copy.createdAt)}
                            </td>

                          </tr>
                        ))}

                      </tbody>

                    </table>

                  </div>
                )}

                <Pagination
                  page={currentPage}
                  size={PAGE_SIZE}
                  totalPages={totalPages}
                  totalElements={filteredCopies.length}
                  onPageChange={setPage}
                  disabled={saving}
                />

              </section>

            </>
          )}

        </>
      )}

    </>
  )
}

export default InventoryPage
