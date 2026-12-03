import { useState } from 'react'

import { Eye, EyeOff } from 'lucide-react'

function FormField({
  label,
  name,
  type = 'text',
  error,
  ...props
}) {
  const [showPassword, setShowPassword] =
    useState(false)

  const isPassword = type === 'password'

  const inputType = isPassword && showPassword
    ? 'text'
    : type

  return (
    <div className="space-y-1.5">

      <label
        htmlFor={name}
        className="block text-sm font-medium
                   text-slate-700"
      >
        {label}
      </label>

      <div className="relative">

        <input
          {...props}
          id={name}
          name={name}
          type={inputType}
          aria-invalid={Boolean(error)}
          aria-describedby={
            error ? `${name}-error` : undefined
          }
          className={`w-full rounded-md border
            bg-white px-3 py-2.5 text-sm
            text-slate-800
            placeholder:text-slate-400
            focus:border-brand-500
            focus:outline-none focus:ring-2
            focus:ring-brand-100
            ${isPassword ? 'pr-11' : ''}
            ${
              error
                ? 'border-red-500'
                : 'border-slate-300'
            }`}
        />

        {isPassword && (
          <button
            type="button"
            aria-label={
              showPassword
                ? 'Hide password'
                : 'Show password'
            }
            aria-pressed={showPassword}
            onClick={() =>
              setShowPassword(!showPassword)
            }
            className="absolute inset-y-0 right-0
                       flex items-center px-3
                       text-slate-500
                       hover:text-slate-800"
          >
            {showPassword
              ? <EyeOff size={17} />
              : <Eye size={17} />
            }
          </button>
        )}

      </div>

      {error && (
        <p
          id={`${name}-error`}
          className="text-xs text-red-700"
        >
          {error}
        </p>
      )}

    </div>
  )
}

export default FormField