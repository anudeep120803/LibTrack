function UserStatus({ enabled }) {
  return (
    <span
      className={`inline-flex items-center gap-2
        whitespace-nowrap text-sm font-medium
        ${
          enabled
            ? 'text-emerald-700'
            : 'text-red-700'
        }`}
    >
      <span
        aria-hidden="true"
        className={`h-2 w-2 rounded-full
          ${
            enabled
              ? 'bg-emerald-600'
              : 'bg-red-600'
          }`}
      />

      {enabled ? 'Enabled' : 'Disabled'}
    </span>
  )
}

export default UserStatus