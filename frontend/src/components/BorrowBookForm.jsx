
import { useEffect, useState } from 'react'

import {
  getInventoryBooks,
  getBookCopies,
} from '../services/inventoryService'

import Button from './Button'
import StatusMessage from './StatusMessage'
import MemberLookup from './MemberLookup'

const selectClass = `
  w-full rounded-md border border-slate-300
  bg-white px-3 py-2.5 text-sm
  focus:border-brand-500 focus:outline-none
  disabled:bg-slate-50 disabled:opacity-60
`

function BorrowBookForm({
  onSubmit,
  onCancel,
  saving,
  error,
}) {
  const [books, setBooks] = useState([])
  const [copies, setCopies] = useState([])

  const [selectedMember, setSelectedMember] =
    useState(null)

  const [bookId, setBookId] = useState('')
  const [bookCopyId, setBookCopyId] = useState('')

  const [booksLoading, setBooksLoading] =
    useState(true)

  const [copiesLoading, setCopiesLoading] =
    useState(false)

  const [booksError, setBooksError] = useState('')
  const [copiesError, setCopiesError] = useState('')

  const [validationError, setValidationError] =
    useState('')

  // Retrieve the book catalog
  useEffect(() => {
    const controller = new AbortController()

    getInventoryBooks(controller.signal)
      .then((result) => {
        if (controller.signal.aborted) return

        if (!Array.isArray(result)) {
          throw new Error('Unexpected book response.')
        }

        setBooks(
          [...result].sort((first, second) =>
            first.title.localeCompare(second.title)
          )
        )
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setBooksError(
            error.response?.data?.message ||
            'Unable to retrieve books.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setBooksLoading(false)
        }
      })

    return () => controller.abort()
  }, [])

  // Retrieve available copies of the selected book
  useEffect(() => {
    if (!bookId) return

    const controller = new AbortController()

    getBookCopies(bookId, controller.signal)
      .then((result) => {
        if (controller.signal.aborted) return

        if (!Array.isArray(result)) {
          throw new Error('Unexpected inventory response.')
        }

        setCopies(
          result
            .filter((copy) =>
              copy.status === 'AVAILABLE'
            )
            .sort((first, second) =>
              first.copyCode.localeCompare(second.copyCode)
            )
        )
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setCopiesError(
            error.response?.data?.message ||
            'Unable to retrieve available copies.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setCopiesLoading(false)
        }
      })

    return () => controller.abort()
  }, [bookId])

  // Handle selected member
  function handleMemberSelect(member) {
    setSelectedMember(member)
    setValidationError('')
  }

  // Reset copy selection when the book changes
  function handleBookChange(event) {
    const id = event.target.value

    setBookId(id)
    setBookCopyId('')
    setCopies([])
    setCopiesError('')
    setValidationError('')
    setCopiesLoading(Boolean(id))
  }

  // Validate and submit the loan request
  function handleSubmit(event) {
    event.preventDefault()

    if (saving) return

    if (!selectedMember) {
      setValidationError(
        'Search for and select a library member.'
      )

      return
    }

    const normalizedMemberId =
      Number(selectedMember.id)

    const normalizedCopyId =
      Number(bookCopyId)

    if (
      !Number.isSafeInteger(normalizedMemberId) ||
      normalizedMemberId <= 0
    ) {
      setValidationError(
        'The selected member is invalid.'
      )

      return
    }

    if (
      !bookId ||
      !copies.some(
        (copy) => copy.id === normalizedCopyId
      )
    ) {
      setValidationError(
        'Select an available physical copy.'
      )

      return
    }

    setValidationError('')

    onSubmit({
      memberId: normalizedMemberId,
      bookCopyId: normalizedCopyId,
    })
  }

  return (
    <section className="mb-6 rounded-md border
                        border-slate-200 bg-white">

      <div className="border-b border-slate-200
                      px-5 py-4">

        <h2 className="font-semibold text-brand-900">
          Issue book
        </h2>

        <p className="mt-1 text-sm text-slate-500">
          Assign an available physical copy to a member.
        </p>

      </div>

      <form
        onSubmit={handleSubmit}
        className="max-w-3xl space-y-5 p-5"
      >

        {(error || validationError) && (
          <StatusMessage
            type="error"
            message={validationError || error}
          />
        )}

        {/* Search and select a library member */}

        <MemberLookup
          selectedMember={selectedMember}
          onSelect={handleMemberSelect}
          disabled={saving}
        />

        {booksError && (
          <StatusMessage
            type="error"
            message={booksError}
          />
        )}

        {/* Book selection */}

        <div className="space-y-1.5">

          <label
            htmlFor="borrow-book"
            className="block text-sm font-medium
                       text-slate-700"
          >
            Book
          </label>

          <select
            id="borrow-book"
            value={bookId}
            onChange={handleBookChange}
            disabled={
              saving ||
              booksLoading ||
              Boolean(booksError)
            }
            className={selectClass}
            required
          >

            <option value="">
              {booksLoading
                ? 'Loading books...'
                : 'Select a book...'}
            </option>

            {books.map((book) => (
              <option key={book.id} value={book.id}>
                {book.title} — {book.isbn}
              </option>
            ))}

          </select>

        </div>

        {copiesError && (
          <StatusMessage
            type="error"
            message={copiesError}
          />
        )}

        {/* Physical copy selection */}

        <div className="space-y-1.5">

          <label
            htmlFor="borrow-copy"
            className="block text-sm font-medium
                       text-slate-700"
          >
            Available physical copy
          </label>

          <select
            id="borrow-copy"
            value={bookCopyId}
            onChange={(event) => {
              setBookCopyId(event.target.value)
              setValidationError('')
            }}
            disabled={
              !bookId ||
              copiesLoading ||
              saving ||
              copies.length === 0
            }
            className={selectClass}
            required
          >

            <option value="">
              {!bookId
                ? 'Select a book first'
                : copiesLoading
                  ? 'Loading available copies...'
                  : copies.length === 0
                    ? 'No available copies'
                    : 'Select physical copy...'}
            </option>

            {copies.map((copy) => (
              <option key={copy.id} value={copy.id}>
                {copy.copyCode} — Copy #{copy.id}
              </option>
            ))}

          </select>

          {bookId && !copiesLoading && !copiesError && (
            <p className="text-xs text-slate-500">
              {copies.length} available copies
            </p>
          )}

        </div>

        <div className="rounded-md border
                        border-slate-200 bg-slate-50
                        p-3 text-sm text-slate-600">

          The loan duration and due date are determined
          by the library server. Member eligibility and
          availability will be checked again before
          issuing the book.

        </div>

        <div className="flex flex-wrap gap-3 border-t
                        border-slate-100 pt-4">

          <Button
            type="submit"
            disabled={
              saving ||
              !selectedMember ||
              !bookCopyId ||
              copiesLoading
            }
          >
            {saving ? 'Issuing book...' : 'Issue book'}
          </Button>

          <Button
            type="button"
            variant="secondary"
            onClick={onCancel}
            disabled={saving}
          >
            Cancel
          </Button>

        </div>

      </form>

    </section>
  )
}

export default BorrowBookForm
