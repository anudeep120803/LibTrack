
import { useEffect, useRef, useState } from 'react'

import {
  Plus,
  Search,
  Pencil,
  Trash2,
  RefreshCw,
  BookOpen,
} from 'lucide-react'

import useAuth from '../hooks/useAuth'

import {
  getBooks,
  createBook,
  updateBook,
  deleteBook,
  getBookAvailability,
} from '../services/bookService'

import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import StatusMessage from '../components/StatusMessage'
import Pagination from '../components/Pagination'
import BookForm from '../components/BookForm'
import ConfirmDialog from '../components/ConfirmDialog'

const initialFilters = {
  page: 0,
  size: 10,
  sortBy: 'title',
  direction: 'asc',
  search: '',
}

function BooksPage() {
  const { hasRole } = useAuth()

  const canManage = hasRole('ADMIN', 'LIBRARIAN')

  const [filters, setFilters] =
    useState(initialFilters)

  const [searchInput, setSearchInput] =
    useState('')

  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [refresh, setRefresh] = useState(0)

  const [formOpen, setFormOpen] = useState(false)
  const [editingBook, setEditingBook] = useState(null)
  const [formError, setFormError] = useState('')
  const [saving, setSaving] = useState(false)

  const [deletingBook, setDeletingBook] =
    useState(null)

  const [deleteError, setDeleteError] =
    useState('')

  const [deleting, setDeleting] =
    useState(false)

  const [availability, setAvailability] =
    useState(null)

  const [availabilityLoading, setAvailabilityLoading] =
    useState(null)

  const [availabilityError, setAvailabilityError] =
    useState('')

  const availabilityRef = useRef(null)

  // Scroll to the availability section
  useEffect(() => {
    if (availability) {
      availabilityRef.current?.scrollIntoView({
        block: 'nearest',
      })
    }
  }, [availability])

  // Retrieve books with server-side pagination
  useEffect(() => {
    const controller = new AbortController()

    getBooks(filters, controller.signal)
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
            'Unable to retrieve books.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [filters, refresh])

  function updateFilters(changes) {
    setLoading(true)
    setError('')
    setSuccess('')
    setAvailability(null)
    setAvailabilityError('')

    setFilters((previous) => ({
      ...previous,
      ...changes,
    }))
  }

  function handleSearch(event) {
    event.preventDefault()

    updateFilters({
      search: searchInput.trim(),
      page: 0,
    })
  }

  function handleSort(event) {
    const [sortBy, direction] =
      event.target.value.split(':')

    updateFilters({
      sortBy,
      direction,
      page: 0,
    })
  }

  function reloadBooks(page = filters.page) {
    setLoading(true)
    setError('')
    setAvailability(null)
    setAvailabilityError('')

    if (page !== filters.page) {
      setFilters((previous) => ({
        ...previous,
        page,
      }))
    } else {
      setRefresh((previous) => previous + 1)
    }
  }

  function openCreateForm() {
    setEditingBook(null)
    setFormError('')
    setSuccess('')
    setFormOpen(true)
  }

  function openEditForm(book) {
    setEditingBook(book)
    setFormError('')
    setSuccess('')
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setEditingBook(null)
    setFormError('')
  }

  // Create or update a book
  async function handleSave(book) {
    setSaving(true)
    setFormError('')
    setSuccess('')

    try {
      if (editingBook) {
        await updateBook(editingBook.id, book)

        setSuccess('Book updated successfully.')
      } else {
        await createBook(book)

        setSuccess('Book created successfully.')
      }

      closeForm()
      reloadBooks(editingBook ? filters.page : 0)
    } catch (error) {
      setFormError(
        error.response?.data?.message ||
        'Unable to save the book.'
      )
    } finally {
      setSaving(false)
    }
  }

  function openDeleteDialog(book) {
    setDeletingBook(book)
    setDeleteError('')
    setSuccess('')
  }

  function closeDeleteDialog() {
    setDeletingBook(null)
    setDeleteError('')
  }

  // Delete a book
  async function handleDelete() {
    if (!deletingBook) {
      return
    }

    setDeleting(true)
    setDeleteError('')

    try {
      await deleteBook(deletingBook.id)

      setSuccess('Book deleted successfully.')

      const nextPage =
        data?.content?.length === 1 &&
        filters.page > 0
          ? filters.page - 1
          : filters.page

      closeDeleteDialog()
      reloadBooks(nextPage)
    } catch (error) {
      setDeleteError(
        error.response?.data?.message ||
        'Unable to delete this book. Check whether it has associated inventory.'
      )
    } finally {
      setDeleting(false)
    }
  }

  // Retrieve physical copy availability
  async function handleAvailability(book) {
    setAvailabilityLoading(book.id)
    setAvailabilityError('')
    setAvailability(null)

    try {
      const result =
        await getBookAvailability(book.id)

      setAvailability(result)
    } catch (error) {
      setAvailabilityError(
        error.response?.data?.message ||
        'Unable to retrieve book availability.'
      )
    } finally {
      setAvailabilityLoading(null)
    }
  }

  const books = data?.content || []

  const busy =
    saving ||
    deleting ||
    availabilityLoading !== null

  return (
    <>
      <PageHeader
        title="Books"
        description={
          canManage
            ? 'Manage and maintain the library catalog.'
            : 'Browse the library catalog and check book availability.'
        }
        actions={
          <>
            <Button
              variant="secondary"
              onClick={() => reloadBooks()}
              disabled={loading || busy}
            >
              <RefreshCw
                size={16}
                className={loading ? 'animate-spin' : ''}
              />

              Refresh
            </Button>

            {canManage && (
              <Button
                onClick={openCreateForm}
                disabled={busy || formOpen}
              >
                <Plus size={17} />

                Add book
              </Button>
            )}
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

      {formOpen && canManage && (
        <BookForm
          key={editingBook?.id ?? 'new'}
          book={editingBook}
          onSubmit={handleSave}
          onCancel={closeForm}
          saving={saving}
          error={formError}
        />
      )}

      {/* Availability details */}

      {availabilityError && (
        <div className="mb-5">
          <StatusMessage
            type="error"
            message={availabilityError}
          />
        </div>
      )}

      {availability && (
        <section
          ref={availabilityRef}
          aria-label="Book availability"
          className="mb-5 rounded-md border
                     border-slate-200 bg-white p-5"
        >

          <div className="mb-4 flex flex-wrap
                          items-center justify-between gap-3">

            <div>
              <h2 className="font-semibold">
                {availability.bookTitle}
              </h2>

              <p className="mt-1 text-xs text-slate-500">
                Physical copy availability
              </p>
            </div>

            <Button
              variant="secondary"
              onClick={() => setAvailability(null)}
            >
              Close
            </Button>

          </div>

          <div className="grid grid-cols-2
                          gap-4 sm:grid-cols-5">

            {[
              ['Total', availability.totalCopies],
              ['Available', availability.availableCopies],
              ['Borrowed', availability.borrowedCopies],
              ['Maintenance', availability.maintenanceCopies],
              ['Lost', availability.lostCopies],
            ].map(([label, value]) => (
              <div key={label}>

                <p className="text-xs text-slate-500">
                  {label}
                </p>

                <p className="mt-1 text-xl font-semibold">
                  {value ?? '—'}
                </p>

              </div>
            ))}

          </div>

        </section>
      )}

      {/* Catalog table */}

      <section className="rounded-md border
                          border-slate-200 bg-white">

        {/* Search and filters */}

        <div className="flex flex-wrap items-center
                        justify-between gap-3
                        border-b border-slate-200 p-4">

          <form
            onSubmit={handleSearch}
            className="flex w-full max-w-md
                       items-center gap-2"
          >

            <div className="relative flex-1">

              <Search
                size={17}
                className="absolute left-3 top-1/2
                           -translate-y-1/2 text-slate-400"
              />

              <input
                aria-label="Search books"
                type="search"
                value={searchInput}
                onChange={(event) =>
                  setSearchInput(event.target.value)
                }
                placeholder="Search title or ISBN..."
                className="w-full rounded-md border
                           border-slate-300 py-2.5
                           pl-9 pr-3 text-sm
                           focus:border-brand-500
                           focus:outline-none"
              />

            </div>

            <Button
              variant="secondary"
              type="submit"
              disabled={busy}
            >
              Search
            </Button>

          </form>

          <div className="flex flex-wrap
                          items-center gap-2">

            <select
              aria-label="Sort books"
              value={`${filters.sortBy}:${filters.direction}`}
              onChange={handleSort}
              disabled={busy}
              className="rounded-md border border-slate-300
                         bg-white px-3 py-2.5
                         text-sm text-slate-600"
            >
              <option value="title:asc">
                Title A–Z
              </option>

              <option value="title:desc">
                Title Z–A
              </option>

              <option value="id:desc">
                Recently added
              </option>

              <option value="id:asc">
                Oldest first
              </option>
            </select>

            <select
              aria-label="Records per page"
              value={filters.size}
              disabled={busy}
              onChange={(event) =>
                updateFilters({
                  size: Number(event.target.value),
                  page: 0,
                })
              }
              className="rounded-md border border-slate-300
                         bg-white px-3 py-2.5
                         text-sm text-slate-600"
            >
              <option value={5}>5 per page</option>
              <option value={10}>10 per page</option>
              <option value={20}>20 per page</option>
            </select>

          </div>

        </div>

        {filters.search && (
          <div className="flex items-center justify-between
                          border-b border-slate-100
                          px-4 py-3 text-sm">

            <p className="text-slate-500">
              Results for “{filters.search}”
            </p>

            <button
              type="button"
              disabled={busy}
              onClick={() => {
                setSearchInput('')

                updateFilters({
                  search: '',
                  page: 0,
                })
              }}
              className="font-medium text-brand-700
                         hover:underline"
            >
              Clear search
            </button>

          </div>
        )}

        {loading && (
          <div className="p-4">
            <StatusMessage message="Loading books..." />
          </div>
        )}

        {error && (
          <div className="p-4">
            <StatusMessage
              type="error"
              message={error}
            />
          </div>
        )}

        {!loading && !error && books.length === 0 && (
          <div className="p-4">
            <StatusMessage
              type="empty"
              message="No books found."
            />
          </div>
        )}

        {!loading && !error && books.length > 0 && (
          <div className="overflow-x-auto">

            <table className="w-full text-left text-sm">

              <thead className="border-b border-slate-200
                                bg-slate-50 text-slate-500">

                <tr>
                  <th
                    scope="col"
                    className="px-5 py-3 font-medium"
                  >
                    Book title
                  </th>

                  <th
                    scope="col"
                    className="px-5 py-3 font-medium"
                  >
                    ISBN
                  </th>

                  <th
                    scope="col"
                    className="px-5 py-3 font-medium"
                  >
                    Description
                  </th>

                  <th
                    scope="col"
                    className="px-5 py-3 font-medium"
                  >
                    Availability
                  </th>

                  {canManage && (
                    <th
                      scope="col"
                      className="px-5 py-3 font-medium"
                    >
                      Actions
                    </th>
                  )}
                </tr>

              </thead>

              <tbody className="divide-y divide-slate-100">

                {books.map((book) => (
                  <tr
                    key={book.id}
                    className="hover:bg-slate-50"
                  >

                    <td className="min-w-44 px-5 py-4">

                      <div className="flex items-start gap-3">

                        <BookOpen
                          size={18}
                          strokeWidth={1.6}
                          className="mt-0.5 shrink-0 text-slate-400"
                        />

                        <span className="font-medium text-brand-900">
                          {book.title}
                        </span>

                      </div>

                    </td>

                    <td className="whitespace-nowrap px-5 py-4
                                   tabular-nums text-slate-600">
                      {book.isbn}
                    </td>

                    <td className="min-w-48 max-w-80
                                   px-5 py-4 text-slate-500">

                      <p
                        className="line-clamp-2"
                        title={book.description}
                      >
                        {book.description || '—'}
                      </p>

                    </td>

                    <td className="whitespace-nowrap px-5 py-4">

                      <button
                        type="button"
                        onClick={() => handleAvailability(book)}
                        disabled={busy}
                        className="text-sm font-medium
                                   text-brand-700 hover:underline
                                   disabled:opacity-50"
                      >
                        {availabilityLoading === book.id
                          ? 'Checking...'
                          : 'Check availability'}
                      </button>

                    </td>

                    {canManage && (
                      <td className="px-5 py-4">

                        <div className="flex items-center gap-1">

                          <button
                            type="button"
                            title="Edit book"
                            aria-label={`Edit ${book.title}`}
                            disabled={busy}
                            onClick={() => openEditForm(book)}
                            className="rounded-md p-2 text-slate-500
                                       hover:bg-slate-100
                                       hover:text-brand-700
                                       disabled:opacity-50"
                          >
                            <Pencil size={16} />
                          </button>

                          <button
                            type="button"
                            title="Delete book"
                            aria-label={`Delete ${book.title}`}
                            disabled={busy || formOpen}
                            onClick={() => openDeleteDialog(book)}
                            className="rounded-md p-2 text-slate-500
                                       hover:bg-red-50
                                       hover:text-red-700
                                       disabled:opacity-50"
                          >
                            <Trash2 size={16} />
                          </button>

                        </div>

                      </td>
                    )}

                  </tr>
                ))}

              </tbody>

            </table>

          </div>
        )}

        {!loading && !error && data && (
          <Pagination
            page={filters.page}
            size={filters.size}
            totalPages={data.totalPages ?? 0}
            totalElements={data.totalElements ?? 0}
            disabled={busy}
            onPageChange={(page) =>
              updateFilters({ page })
            }
          />
        )}

      </section>

      {deletingBook && (
        <ConfirmDialog
          title="Delete book"
          message={`Are you sure you want to delete
            "${deletingBook.title}"? This action cannot
            be undone. Books with associated inventory
            may be protected from deletion.`}
          onConfirm={handleDelete}
          onCancel={closeDeleteDialog}
          busy={deleting}
          error={deleteError}
        />
      )}

    </>
  )
}

export default BooksPage
