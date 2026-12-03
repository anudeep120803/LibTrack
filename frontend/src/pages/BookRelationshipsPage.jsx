
import { useEffect, useState } from 'react'

import {
  Save,
  RefreshCw,
  Link2,
  Undo2,
} from 'lucide-react'

import axiosClient from '../api/axiosClient'

import { getAuthors } from '../services/authorService'
import { getCategories } from '../services/categoryService'

import {
  getBookRelationships,
  updateBookRelationships,
} from '../services/bookRelationshipService'

import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import StatusMessage from '../components/StatusMessage'
import RelationshipSelector from '../components/RelationshipSelector'

function extractRecords(response) {
  const records = Array.isArray(response)
    ? response
    : response?.content

  if (!Array.isArray(records)) {
    throw new Error('Unexpected API response.')
  }

  if (
    !Array.isArray(response) &&
    response.totalPages > 1
  ) {
    throw new Error(
      'The API returned an incomplete record list.'
    )
  }

  return records
}

function sameIds(first, second) {
  return (
    first.length === second.length &&
    first.every((id) => second.includes(id))
  )
}

function BookRelationshipsPage() {
  const [books, setBooks] = useState([])
  const [authors, setAuthors] = useState([])
  const [categories, setCategories] = useState([])

  const [selectedBookId, setSelectedBookId] =
    useState('')

  const [relationships, setRelationships] =
    useState(null)

  const [authorIds, setAuthorIds] = useState([])
  const [categoryIds, setCategoryIds] = useState([])

  const [loading, setLoading] = useState(true)

  const [
    relationshipsLoading,
    setRelationshipsLoading,
  ] = useState(false)

  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')
  const [relationshipError, setRelationshipError] =
    useState('')

  const [saveError, setSaveError] = useState('')
  const [success, setSuccess] = useState('')

  const [refresh, setRefresh] = useState(0)

  // Retrieve available books, authors and categories
  useEffect(() => {
    const controller = new AbortController()

    Promise.all([
      axiosClient.get('/books', {
        signal: controller.signal,
      }),

      getAuthors(controller.signal),

      getCategories(controller.signal),
    ])
      .then(([bookResponse, authorResponse, categoryResponse]) => {
        if (controller.signal.aborted) {
          return
        }

        const bookRecords = extractRecords(
          bookResponse.data
        )

        const authorRecords = extractRecords(
          authorResponse
        )

        const categoryRecords = extractRecords(
          categoryResponse
        )

        setBooks(
          [...bookRecords].sort(
            (first, second) =>
              first.title.localeCompare(second.title)
          )
        )

        setAuthors(authorRecords)
        setCategories(categoryRecords)
        setError('')
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setError(
            error.response?.data?.message ||
            error.message ||
            'Unable to load library records.'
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

  // Load existing assignments when a book is selected
  useEffect(() => {
    if (!selectedBookId) {
      return
    }

    const controller = new AbortController()

    getBookRelationships(
      selectedBookId,
      controller.signal
    )
      .then((result) => {
        if (controller.signal.aborted) {
          return
        }

        if (
          !Array.isArray(result.authors) ||
          !Array.isArray(result.categories)
        ) {
          throw new Error(
            'Unexpected relationship response.'
          )
        }

        setRelationships(result)

        setAuthorIds(
          result.authors.map((author) => author.id)
        )

        setCategoryIds(
          result.categories.map(
            (category) => category.id
          )
        )

        setRelationshipError('')
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setRelationships(null)

          setRelationshipError(
            error.response?.data?.message ||
            error.message ||
            'Unable to retrieve book relationships.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setRelationshipsLoading(false)
        }
      })

    return () => controller.abort()
  }, [selectedBookId, refresh])

  const selectedBook = books.find(
    (book) => String(book.id) === selectedBookId
  )

  const hasChanges = Boolean(
    relationships &&
    (
      !sameIds(
        authorIds,
        relationships.authors.map(
          (author) => author.id
        )
      ) ||
      !sameIds(
        categoryIds,
        relationships.categories.map(
          (category) => category.id
        )
      )
    )
  )

  function handleBookChange(event) {
    if (
      hasChanges &&
      !window.confirm(
        'Discard unsaved relationship changes?'
      )
    ) {
      return
    }

    const id = event.target.value

    setSelectedBookId(id)
    setRelationships(null)
    setAuthorIds([])
    setCategoryIds([])
    setRelationshipError('')
    setSaveError('')
    setSuccess('')
    setRelationshipsLoading(Boolean(id))
  }

  function handleRefresh() {
    if (
      hasChanges &&
      !window.confirm(
        'Discard unsaved changes and refresh?'
      )
    ) {
      return
    }

    setLoading(true)
    setError('')
    setRelationshipError('')
    setSaveError('')
    setSuccess('')
    setRelationships(null)
    setRelationshipsLoading(Boolean(selectedBookId))

    setRefresh((previous) => previous + 1)
  }

  function handleReset() {
    if (!relationships) {
      return
    }

    setAuthorIds(
      relationships.authors.map(
        (author) => author.id
      )
    )

    setCategoryIds(
      relationships.categories.map(
        (category) => category.id
      )
    )

    setSaveError('')
    setSuccess('')
  }

  async function handleSave() {
    if (
      !selectedBookId ||
      !relationships ||
      !hasChanges ||
      saving
    ) {
      return
    }

    if (
      authorIds.length > 50 ||
      categoryIds.length > 50
    ) {
      setSaveError(
        'A maximum of 50 authors and categories is allowed per group.'
      )

      return
    }

    setSaving(true)
    setSaveError('')
    setSuccess('')

    try {
      await updateBookRelationships(
        selectedBookId,
        {
          authorIds,
          categoryIds,
        }
      )

      // Retrieve the saved state from the backend
      const result = await getBookRelationships(
        selectedBookId
      )

      setRelationships(result)

      setAuthorIds(
        result.authors.map(
          (author) => author.id
        )
      )

      setCategoryIds(
        result.categories.map(
          (category) => category.id
        )
      )

      setSuccess(
        'Book relationships saved successfully.'
      )
    } catch (error) {
      setSaveError(
        error.response?.data?.message ||
        'Unable to save or verify the relationships. Refresh to check the current saved assignments.'
      )
    } finally {
      setSaving(false)
    }
  }

  return (
    <>
      <PageHeader
        title="Book relationships"
        description="Manage author and category assignments for books."
        actions={
          <Button
            variant="secondary"
            onClick={handleRefresh}
            disabled={
              loading ||
              relationshipsLoading ||
              saving
            }
          >
            <RefreshCw
              size={16}
              className={
                loading ? 'animate-spin' : ''
              }
            />

            Refresh
          </Button>
        }
      />

      {loading && (
        <StatusMessage
          message="Loading library records..."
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
          <section className="mb-5 rounded-md
                              border border-slate-200
                              bg-white p-5">

            <label
              htmlFor="relationship-book"
              className="mb-2 block text-sm
                         font-medium text-slate-700"
            >
              Select book
            </label>

            <select
              id="relationship-book"
              value={selectedBookId}
              onChange={handleBookChange}
              disabled={saving}
              className="w-full max-w-xl
                         rounded-md border
                         border-slate-300 bg-white
                         px-3 py-2.5 text-sm
                         focus:border-brand-500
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

          {!selectedBookId && (
            <section className="rounded-md border
                                border-slate-200
                                bg-white px-5 py-12
                                text-center">

              <Link2
                size={30}
                strokeWidth={1.5}
                className="mx-auto mb-3 text-slate-400"
              />

              <h2 className="font-medium text-slate-700">
                Select a book to get started
              </h2>

              <p className="mt-2 text-sm text-slate-500">
                Existing author and category
                assignments will appear here.
              </p>

            </section>
          )}

          {relationshipsLoading && (
            <StatusMessage
              message="Loading book relationships..."
            />
          )}

          {relationshipError && (
            <StatusMessage
              type="error"
              message={relationshipError}
            />
          )}

          {!relationshipsLoading &&
            relationships && (
            <>
              {success && (
                <div className="mb-5">
                  <StatusMessage
                    type="success"
                    message={success}
                  />
                </div>
              )}

              {saveError && (
                <div className="mb-5">
                  <StatusMessage
                    type="error"
                    message={saveError}
                  />
                </div>
              )}

              <div className="mb-4">

                <h2 className="text-lg font-semibold
                               text-brand-900">
                  {relationships.title}
                </h2>

                <p className="mt-1 text-sm
                              text-slate-500">
                  Select all applicable authors
                  and subject categories.
                </p>

              </div>

              <div className="grid items-start
                              gap-5 lg:grid-cols-2">

                <RelationshipSelector
                  key={`authors-${selectedBookId}`}
                  title="Authors"
                  items={authors}
                  selectedIds={authorIds}
                  disabled={saving}
                  onChange={(ids) => {
                    setAuthorIds(ids)
                    setSuccess('')
                    setSaveError('')
                  }}
                />

                <RelationshipSelector
                  key={`categories-${selectedBookId}`}
                  title="Categories"
                  items={categories}
                  selectedIds={categoryIds}
                  disabled={saving}
                  onChange={(ids) => {
                    setCategoryIds(ids)
                    setSuccess('')
                    setSaveError('')
                  }}
                />

              </div>

              <div className="mt-5 flex flex-wrap
                              items-center
                              justify-between gap-4
                              rounded-md border
                              border-slate-200
                              bg-white p-4">

                <p className="text-sm text-slate-500">

                  {hasChanges
                    ? 'You have unsaved changes.'
                    : 'All relationships are up to date.'}

                </p>

                <div className="flex flex-wrap gap-2">

                  <Button
                    variant="secondary"
                    onClick={handleReset}
                    disabled={!hasChanges || saving}
                  >
                    <Undo2 size={16} />

                    Reset changes
                  </Button>

                  <Button
                    onClick={handleSave}
                    disabled={!hasChanges || saving}
                  >
                    <Save size={16} />

                    {saving
                      ? 'Saving...'
                      : 'Save relationships'}
                  </Button>

                </div>

              </div>

            </>
          )}

        </>
      )}

    </>
  )
}

export default BookRelationshipsPage
