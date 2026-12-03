import { useState } from 'react'

import {
  Link,
  Navigate,
  useNavigate,
} from 'react-router-dom'

import AuthLayout from '../layouts/AuthLayout'
import FormField from '../components/FormField'
import useAuth from '../hooks/useAuth'

import { registerUser } from '../services/authService'

function RegisterPage() {
  const navigate = useNavigate()

  const { isAuthenticated } = useAuth()

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    confirmPassword: '',
  })

  const [errors, setErrors] = useState({})
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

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

    setError('')
  }

  function validateForm() {
    const validationErrors = {}

    if (form.fullName.trim().length < 2) {
      validationErrors.fullName =
        'Enter your full name.'
    }

    if (
      !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(
        form.email.trim()
      )
    ) {
      validationErrors.email =
        'Enter a valid email address.'
    }

    if (form.password.length < 8) {
      validationErrors.password =
        'Use at least 8 characters.'
    }

    if (
      new TextEncoder().encode(
        form.password
      ).length > 72
    ) {
      validationErrors.password =
        'Password must not exceed 72 bytes.'
    }

    if (form.password !== form.confirmPassword) {
      validationErrors.confirmPassword =
        'Passwords do not match.'
    }

    setErrors(validationErrors)

    return Object.keys(validationErrors).length === 0
  }

  async function handleSubmit(event) {
    event.preventDefault()

    setError('')

    if (!validateForm()) {
      return
    }

    setLoading(true)

    try {
      await registerUser({
        fullName: form.fullName.trim(),
        email: form.email.trim().toLowerCase(),
        password: form.password,
      })

      navigate('/login', {
        replace: true,
        state: {
          registered: true,
        },
      })
    } catch (error) {
      if (error.response?.status === 409) {
        setError(
          'An account with this email already exists.'
        )
      } else {
        setError(
          error.response?.data?.message ||
          'Registration failed. Please try again.'
        )
      }
    } finally {
      setLoading(false)
    }
  }

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />
  }

  return (
    <AuthLayout
      title="Create an account"
      description="Register as a member of the library."
      footer={
        <p className="text-slate-500">
          Already have an account?{' '}

          <Link
            to="/login"
            className="font-medium text-brand-700
                       hover:underline"
          >
            Sign in
          </Link>
        </p>
      }
    >

      <form
        onSubmit={handleSubmit}
        className="space-y-4"
      >

        {error && (
          <div
            role="alert"
            className="rounded-md border
                       border-red-200 bg-red-50
                       p-3 text-sm text-red-700"
          >
            {error}
          </div>
        )}

        <FormField
          label="Full name"
          name="fullName"
          value={form.fullName}
          onChange={handleChange}
          error={errors.fullName}
          autoComplete="name"
          placeholder="Enter your full name"
          required
        />

        <FormField
          label="Email address"
          name="email"
          type="email"
          value={form.email}
          onChange={handleChange}
          error={errors.email}
          autoComplete="email"
          placeholder="you@example.com"
          required
        />

        <FormField
          label="Password"
          name="password"
          type="password"
          value={form.password}
          onChange={handleChange}
          error={errors.password}
          autoComplete="new-password"
          placeholder="At least 8 characters"
          required
        />

        <FormField
          label="Confirm password"
          name="confirmPassword"
          type="password"
          value={form.confirmPassword}
          onChange={handleChange}
          error={errors.confirmPassword}
          autoComplete="new-password"
          placeholder="Re-enter your password"
          required
        />

        <p className="text-xs leading-relaxed
                      text-slate-500">
          Your account will be registered as a
          library member. Staff accounts are
          managed by the administrator.
        </p>

        <button
          type="submit"
          disabled={loading}
          className="w-full rounded-md bg-brand-700
                     px-4 py-2.5 font-medium
                     text-white hover:bg-brand-800
                     disabled:opacity-60"
        >
          {loading
            ? 'Creating account...'
            : 'Create account'
          }
        </button>

      </form>

    </AuthLayout>
  )
}

export default RegisterPage