import { useState } from 'react'

import Button from './Button'
import FormField from './FormField'
import StatusMessage from './StatusMessage'

function BookCopyForm({
  book,
  onSubmit,
  onCancel,
  saving,
  error,
}) {
  const [copyCode, setCopyCode] = useState('')
  const [validationError, setValidationError] =
    useState('')

  function handleSubmit(event) {
    event.preventDefault()

    const normalizedCode = copyCode.trim()

    if (!normalizedCode) {
      setValidationError(
        'Copy code is required.'
      )

      return
    }

    if (normalizedCode.length > 50) {
      setValidationError(
        'Copy code must not exceed 50 characters.'
      )

      return
    }

    if (!/^[a-zA-Z0-9-]+$/.test(normalizedCode)) {
      setValidationError(
        'Use only letters, numbers and hyphens.'
      )

      return
    }

    setValidationError('')

    onSubmit({
      bookId: book.id,
      copyCode: normalizedCode,
    })
  }

  return (
    <section className="mb-6 rounded-md border
                        border-slate-200 bg-white">

      <div className="border-b border-slate-200
                      px-5 py-4">

        <h2 className="font-semibold text-brand-900">
          Add physical copy
        </h2>

        <p className="mt-1 text-sm text-slate-500">
          Register another physical copy of {book.title}.
        </p>

      </div>

      <form
        onSubmit={handleSubmit}
        className="max-w-2xl space-y-5 p-5"
      >

        {error && (
          <StatusMessage
            type="error"
            message={error}
          />
        )}

        <div className="rounded-md border
                        border-slate-200
                        bg-slate-50 p-4">

          <p className="text-xs text-slate-500">
            Selected book
          </p>

          <p className="mt-1 font-medium text-brand-900">
            {book.title}
          </p>

          <p className="mt-1 text-xs text-slate-500">
            ISBN: {book.isbn}
          </p>

        </div>

        <FormField
          label="Copy code"
          name="copyCode"
          value={copyCode}
          onChange={(event) => {
            setCopyCode(event.target.value)
            setValidationError('')
          }}
          placeholder="Example: CC-004"
          error={validationError}
          maxLength={50}
          disabled={saving}
          required
        />

        <p className="text-xs leading-relaxed
                      text-slate-500">

          Every physical copy requires a unique
          identification code. Use letters, numbers
          and hyphens only.

        </p>

        <div className="flex flex-wrap gap-3
                        border-t border-slate-100 pt-4">

          <Button type="submit" disabled={saving}>
            {saving ? 'Adding copy...' : 'Add copy'}
          </Button>

          <Button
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

export default BookCopyForm