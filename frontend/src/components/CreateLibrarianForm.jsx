
import { useState } from 'react'

import {
  Eye,
  EyeOff,
  ShieldCheck,
} from 'lucide-react'

import Button from './Button'
import FormField from './FormField'
import StatusMessage from './StatusMessage'

function CreateLibrarianForm({
  onSubmit,
  onCancel,
  saving,
  error,
}) {
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] =
    useState('')

  const [showPassword, setShowPassword] =
    useState(false)

  const [validationError, setValidationError] =
    useState('')

  function handleSubmit(event) {
    event.preventDefault()

    const normalizedName = fullName.trim()
    const normalizedEmail =
      email.trim().toLowerCase()

    if (
      normalizedName.length < 2 ||
      normalizedName.length > 100
    ) {
      setValidationError(
        'Full name must be between 2 and 100 characters.'
      )
      return
    }

    if (
      !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(
        normalizedEmail
      ) ||
      normalizedEmail.length > 254
    ) {
      setValidationError(
        'Please enter a valid email address.'
      )
      return
    }

    if (
      password.trim().length === 0 ||
      password.length < 12 ||
      new TextEncoder().encode(password).length > 72
    ) {
      setValidationError(
        'Password must contain at least 12 characters ' +
        'and must not exceed 72 bytes.'
      )
      return
    }

    if (password !== confirmPassword) {
      setValidationError(
        'Passwords do not match.'
      )
      return
    }

    setValidationError('')

    onSubmit({
      fullName: normalizedName,
      email: normalizedEmail,
      password,
    })
  }

  return (
    <section className="mb-6 rounded-md border
                        border-slate-200 bg-white">

      <div className="border-b border-slate-200
                      px-5 py-4">

        <h2 className="font-semibold text-brand-900">
          Create librarian account
        </h2>

        <p className="mt-1 text-sm text-slate-500">
          Register a new member of the library staff.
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

        <FormField
          label="Full name"
          name="fullName"
          value={fullName}
          onChange={(event) => {
            setFullName(event.target.value)
            setValidationError('')
          }}
          placeholder="Enter full name"
          minLength={2}
          maxLength={100}
          disabled={saving}
          autoComplete="off"
          required
        />

        <FormField
          label="Email address"
          name="email"
          type="email"
          value={email}
          onChange={(event) => {
            setEmail(event.target.value)
            setValidationError('')
          }}
          placeholder="librarian@example.com"
          maxLength={254}
          disabled={saving}
          autoComplete="off"
          required
        />

        <div className="space-y-1.5">

          <label
            htmlFor="librarian-password"
            className="block text-sm font-medium
                       text-slate-700"
          >
            Password
          </label>

          <div className="relative">

            <input
              id="librarian-password"
              type={showPassword ? 'text' : 'password'}
              value={password}
              onChange={(event) => {
                setPassword(event.target.value)
                setValidationError('')
              }}
              placeholder="Enter initial password"
              minLength={12}
              maxLength={72}
              autoComplete="new-password"
              disabled={saving}
              required
              className="w-full rounded-md border
                         border-slate-300 px-3 py-2.5
                         pr-11 text-sm
                         focus:border-brand-500
                         focus:outline-none"
            />

            <button
              type="button"
              aria-label={
                showPassword
                  ? 'Hide password'
                  : 'Show password'
              }
              onClick={() =>
                setShowPassword((previous) => !previous)
              }
              className="absolute right-3 top-1/2
                         -translate-y-1/2
                         text-slate-500"
            >
              {showPassword
                ? <EyeOff size={18} />
                : <Eye size={18} />}
            </button>

          </div>

          <p className="text-xs text-slate-500">
            Minimum 12 characters and maximum 72 bytes.
          </p>

        </div>

        <FormField
          label="Confirm password"
          name="confirmPassword"
          type="password"
          value={confirmPassword}
          onChange={(event) => {
            setConfirmPassword(event.target.value)
            setValidationError('')
          }}
          placeholder="Re-enter the password"
          autoComplete="new-password"
          maxLength={72}
          disabled={saving}
          required
        />

        <div className="flex items-start gap-3
                        rounded-md border
                        border-slate-200 bg-slate-50
                        p-4">

          <ShieldCheck
            size={21}
            className="mt-0.5 shrink-0
                       text-brand-700"
          />

          <div>
            <p className="text-sm font-medium
                          text-brand-900">
              Librarian permissions
            </p>

            <p className="mt-1 text-xs leading-relaxed
                          text-slate-600">
              This account can manage the catalog,
              physical inventory and book circulation.
              Administrator-only user management
              will remain restricted.
            </p>
          </div>

        </div>

        <div className="flex flex-wrap gap-3
                        border-t border-slate-100 pt-4">

          <Button type="submit" disabled={saving}>
            {saving
              ? 'Creating account...'
              : 'Create librarian'}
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

export default CreateLibrarianForm
