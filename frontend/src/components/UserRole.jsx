const roleLabels = {
  ADMIN: 'Administrator',
  LIBRARIAN: 'Librarian',
  MEMBER: 'Member',
}

function UserRole({ roles = [] }) {
  if (roles.length === 0) {
    return (
      <span className="text-sm text-slate-400">
        No role assigned
      </span>
    )
  }

  return (
    <div className="flex flex-wrap gap-1.5">

      {roles.map((role) => (
        <span
          key={role}
          className="inline-flex items-center
                     rounded border border-slate-200
                     bg-slate-50 px-2.5 py-1
                     text-xs font-medium
                     text-slate-700"
        >
          {roleLabels[role] || role}
        </span>
      ))}

    </div>
  )
}

export default UserRole