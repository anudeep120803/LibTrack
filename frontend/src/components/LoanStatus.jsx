function LoanStatus({ status, overdue }) {
  let label = status || 'Unknown'
  let textColor = 'text-slate-600'
  let dotColor = 'bg-slate-400'

  if (status === 'RETURNED') {
    label = 'Returned'
    textColor = 'text-emerald-700'
    dotColor = 'bg-emerald-600'
  } else if (status === 'BORROWED' && overdue) {
    label = 'Overdue'
    textColor = 'text-red-700'
    dotColor = 'bg-red-600'
  } else if (status === 'BORROWED') {
    label = 'Borrowed'
    textColor = 'text-blue-700'
    dotColor = 'bg-blue-600'
  }

  return (
    <span
      className={`inline-flex items-center gap-2
        whitespace-nowrap text-sm font-medium
        ${textColor}`}
    >
      <span
        aria-hidden="true"
        className={`h-2 w-2 rounded-full ${dotColor}`}
      />

      {label}
    </span>
  )
}

export default LoanStatus