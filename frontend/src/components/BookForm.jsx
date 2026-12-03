import { useState } from 'react'

import FormField from './FormField'
import Button from './Button'
import StatusMessage from './StatusMessage'

function BookForm({
  book,
  onSubmit,
  onCancel,
  saving,
  error,
}) {
  const [form, setForm] = useState({
    title: book?.title || '',
    isbn: book?.isbn || '',
    description: book?.description || '',
  })

  const [errors, setErrors] = useState({})

  function handleChange(event) {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))

    setErrors((previous) => ({
      ...previous,
      [name]: '',
    }))
  }

  function handleSubmit(event) {
    event.preventDefault()

    const validationErrors = {}

    if (!form.title.trim()) {
      validationErrors.title =
        'Book title is required.'
    }

    if (!form.isbn.trim()) {
      validationErrors.isbn =
        'ISBN is required.'
    }

    setErrors(validationErrors)

    if (Object.keys(validationErrors).length > 0) {
      return
    }

    onSubmit({
      title: form.title.trim(),
      isbn: form.isbn.trim(),
      description: form.description.trim(),
    })
  }

  return (
    <section className="mb-6 rounded-md border
                        border-slate-200 bg-white">

      <div className="border-b border-slate-200 px-5 py-4">

        <h2 className="font-semibold text-brand-900">
          {book ? 'Edit book' : 'Add a new book'}
        </h2>

        <p className="mt-1 text-xs text-slate-500">
          Enter the book information below.
        </p>

      </div>

      <form
        onSubmit={handleSubmit}
        className="max-w-3xl space-y-5 p-5"
      >

        {error && (
          <StatusMessage
            type="error"
            message={error}
          />
        )}

        <FormField
          label="Book title"
          name="title"
          value={form.title}
          onChange={handleChange}
          error={errors.title}
          placeholder="Enter book title"
          maxLength={255}
          required
        />

        <FormField
          label="ISBN"
          name="isbn"
          value={form.isbn}
          onChange={handleChange}
          error={errors.isbn}
          placeholder="Enter ISBN"
          maxLength={255}
          required
        />

        <div className="space-y-1.5">

          <label
            htmlFor="description"
            className="block text-sm font-medium
                       text-slate-700"
          >
            Description
          </label>

          <textarea
            id="description"
            name="description"
            value={form.description}
            onChange={handleChange}
            rows={4}
            maxLength={255}
            placeholder="Enter a brief description"
            className="w-full resize-y rounded-md
                       border border-slate-300
                       px-3 py-2.5 text-sm
                       focus:border-brand-500
                       focus:outline-none
                       focus:ring-2 focus:ring-brand-100"
          />

          <p className="text-right text-xs text-slate-400">
            {form.description.length}/255
          </p>

        </div>

        <div className="flex flex-wrap items-center gap-3
                        border-t border-slate-100 pt-4">

          <Button type="submit" disabled={saving}>
            {saving
              ? 'Saving...'
              : book
                ? 'Save changes'
                : 'Create book'}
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

export default BookForm