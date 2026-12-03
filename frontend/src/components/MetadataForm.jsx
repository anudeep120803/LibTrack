import { useState } from 'react'

import Button from './Button'
import FormField from './FormField'
import StatusMessage from './StatusMessage'

function MetadataForm({
  item,
  config,
  onSubmit,
  onCancel,
  saving,
  error,
}) {
  const [form, setForm] = useState({
    name: item?.name || '',
    [config.textField]:
      item?.[config.textField] || '',
  })

  const [nameError, setNameError] = useState('')

  function handleChange(event) {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))

    if (name === 'name') {
      setNameError('')
    }
  }

  function handleSubmit(event) {
    event.preventDefault()

    if (!form.name.trim()) {
      setNameError(`${config.label} name is required.`)
      return
    }

    onSubmit({
      name: form.name.trim(),

      [config.textField]:
        form[config.textField].trim(),
    })
  }

  return (
    <section className="mb-6 rounded-md border
                        border-slate-200 bg-white">

      <div className="border-b border-slate-200 px-5 py-4">

        <h2 className="font-semibold text-brand-900">
          {item
            ? `Edit ${config.singular}`
            : `Add ${config.singular}`}
        </h2>

        <p className="mt-1 text-xs text-slate-500">
          Enter the information below.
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
          label={`${config.label} name`}
          name="name"
          value={form.name}
          onChange={handleChange}
          error={nameError}
          maxLength={config.nameMax}
          disabled={saving}
          required
        />

        <div className="space-y-1.5">

          <label
            htmlFor={config.textField}
            className="block text-sm font-medium
                       text-slate-700"
          >
            {config.textLabel}
          </label>

          <textarea
            id={config.textField}
            name={config.textField}
            value={form[config.textField]}
            onChange={handleChange}
            maxLength={config.textMax}
            rows={5}
            disabled={saving}
            className="w-full resize-y rounded-md
                       border border-slate-300
                       px-3 py-2.5 text-sm
                       focus:border-brand-500
                       focus:outline-none
                       focus:ring-2 focus:ring-brand-100"
          />

          <p className="text-right text-xs text-slate-400">

            {form[config.textField].length}
            /{config.textMax}

          </p>

        </div>

        <div className="flex gap-3 border-t
                        border-slate-100 pt-4">

          <Button type="submit" disabled={saving}>

            {saving
              ? 'Saving...'
              : item
                ? 'Save changes'
                : `Create ${config.singular}`}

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

export default MetadataForm