function StatCard({
  label,
  value,
  description,
  icon: Icon,
  warning = false,
}) {
  return (
    <article className="rounded-md border
                        border-slate-200 bg-white p-5">

      <div className="flex items-center justify-between gap-3">

        <p className="text-sm font-medium text-slate-500">
          {label}
        </p>

        {Icon && (
          <Icon
            size={20}
            strokeWidth={1.6}
            className="shrink-0 text-slate-400"
          />
        )}

      </div>

      <p className={`mt-3 text-3xl font-semibold
        tabular-nums ${
          warning
            ? 'text-red-700'
            : 'text-brand-900'
        }`}
      >
        {value ?? '—'}
      </p>

      {description && (
        <p className="mt-2 text-xs text-slate-500">
          {description}
        </p>
      )}

    </article>
  )
}

export default StatCard