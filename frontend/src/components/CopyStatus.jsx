function CopyStatus({ status }) {
  const configurations = {
    AVAILABLE: {
      label: 'Available',
      text: 'text-emerald-700',
      dot: 'bg-emerald-600',
    },

    BORROWED: {
      label: 'Borrowed',
      text: 'text-blue-700',
      dot: 'bg-blue-600',
    },

    MAINTENANCE: {
      label: 'Maintenance',
      text: 'text-amber-700',
      dot: 'bg-amber-500',
    },

    LOST: {
      label: 'Lost',
      text: 'text-red-700',
      dot: 'bg-red-600',
    },
  }

  const configuration =
    configurations[status] || {
      label: status || 'Unknown',
      text: 'text-slate-600',
      dot: 'bg-slate-400',
    }

  return (
    <span
      className={`inline-flex items-center gap-2
        whitespace-nowrap text-sm font-medium
        ${configuration.text}`}
    >
      <span
        aria-hidden="true"
        className={`h-2 w-2 rounded-full
          ${configuration.dot}`}
      />

      {configuration.label}
    </span>
  )
}

export default CopyStatus