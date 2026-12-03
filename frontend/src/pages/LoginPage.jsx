import { useState } from 'react'

import {
  Link,
  Navigate,
  useNavigate,
  useLocation,
} from 'react-router-dom'

import AuthLayout from '../layouts/AuthLayout'
import FormField from '../components/FormField'
import useAuth from '../hooks/useAuth'

function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()

  const {
    login,
    isAuthenticated,
  } = useAuth()

  const [form, setForm] = useState({
    email: '',
    password: '',
  })

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  function handleChange(event) {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))

    setError('')
  }

  async function handleSubmit(event) {
    event.preventDefault()

    setError('')
    setLoading(true)

    try {
      await login({
        email: form.email.trim().toLowerCase(),
        password: form.password,
      })

      navigate('/dashboard', {
        replace: true,
      })
    } catch (error) {
      const status = error.response?.status

      if (status === 401) {
        setError('Invalid email or password.')
      } else if (status === 403) {
        setError(
          'Your account is not permitted to sign in.'
        )
      } else {
        setError(
          error.response?.data?.message ||
          'Unable to sign in. Please try again.'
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
      title="Sign in"
      description="Enter your library account credentials."
      footer={
        <p className="text-slate-500">
          New member?{' '}

          <Link
            to="/register"
            className="font-medium text-brand-700
                       hover:underline"
          >
            Create an account
          </Link>
        </p>
      }
    >

      <form
        onSubmit={handleSubmit}
        className="space-y-5"
      >

        {location.state?.registered && (
          <div
            role="status"
            className="rounded-md border
                       border-emerald-200
                       bg-emerald-50 p-3
                       text-sm text-emerald-800"
          >
            Registration successful.
            You can now sign in.
          </div>
        )}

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
          label="Email address"
          name="email"
          type="email"
          value={form.email}
          onChange={handleChange}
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
          autoComplete="current-password"
          placeholder="Enter your password"
          required
        />

        <button
          type="submit"
          disabled={loading}
          className="w-full rounded-md bg-brand-700
                     px-4 py-2.5 font-medium
                     text-white transition-colors
                     hover:bg-brand-800
                     disabled:opacity-60"
        >
          {loading ? 'Signing in...' : 'Sign in'}
        </button>

      </form>

    </AuthLayout>
  )
}

export default LoginPage