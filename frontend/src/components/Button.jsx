function Button({
  children,
  variant = 'primary',
  className = '',
  type = 'button',
  ...props
}) {
  const variants = {
    primary:
      'bg-brand-700 text-white hover:bg-brand-800',

    secondary:
      'border border-slate-300 bg-white text-slate-700 hover:bg-slate-50',

    danger:
      'bg-red-700 text-white hover:bg-red-800',

    ghost:
      'text-slate-600 hover:bg-slate-100',
  }

  return (
    <button
      {...props}
      type={type}
      className={`inline-flex items-center justify-center
        gap-2 rounded-md px-3.5 py-2.5 text-sm
        font-medium transition-colors disabled:opacity-50
        ${variants[variant]} ${className}`}
    >
      {children}
    </button>
  )
}

export default Button