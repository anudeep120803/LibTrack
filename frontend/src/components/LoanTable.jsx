
import LoanStatus from './LoanStatus'
import StatusMessage from './StatusMessage'

function formatDate(value) {
  if (!value) return '—'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return '—'
  }

  return date.toLocaleDateString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
}

function LoanTable({
  loans = [],
  showMember = true,
  onReturn,
  busy = false,
}) {
  if (loans.length === 0) {
    return (
      <div className="p-4">
        <StatusMessage
          type="empty"
          message="No loan records found."
        />
      </div>
    )
  }

  const headings = [
    'Loan ID',
    ...(showMember ? ['Member'] : []),
    'Book / Copy',
    'Borrowed',
    'Due date',
    'Returned',
    'Status',
    ...(onReturn ? ['Actions'] : []),
  ]

  return (
    <div className="overflow-x-auto">

      <table className="w-full text-left text-sm">

        <thead className="border-b border-slate-200
                          bg-slate-50 text-slate-500">

          <tr>
            {headings.map((heading) => (
              <th
                key={heading}
                scope="col"
                className="whitespace-nowrap px-5
                           py-3 font-medium"
              >
                {heading}
              </th>
            ))}
          </tr>

        </thead>

        <tbody className="divide-y divide-slate-100">

          {loans.map((loan) => (
            <tr
              key={loan.id}
              className="hover:bg-slate-50"
            >

              <td className="px-5 py-4 text-slate-500">
                #{loan.id}
              </td>

              {showMember && (
                <td className="min-w-36 px-5 py-4">

                  <p className="font-medium
                                text-brand-900">
                    {loan.memberName}
                  </p>

                  <p className="mt-1 text-xs
                                text-slate-500">
                    Member #{loan.memberId}
                  </p>

                </td>
              )}

              <td className="min-w-44 px-5 py-4">

                <p className="font-medium text-brand-900">
                  {loan.bookTitle}
                </p>

                <p className="mt-1 text-xs text-slate-500">
                  {loan.copyCode}
                </p>

              </td>

              <td className="whitespace-nowrap px-5
                             py-4 text-slate-600">
                {formatDate(loan.borrowedAt)}
              </td>

              <td
                className={`whitespace-nowrap px-5 py-4
                  ${
                    loan.overdue &&
                    loan.status !== 'RETURNED'
                      ? 'font-medium text-red-700'
                      : 'text-slate-600'
                  }`}
              >
                {formatDate(loan.dueAt)}
              </td>

              <td className="whitespace-nowrap px-5
                             py-4 text-slate-600">
                {formatDate(loan.returnedAt)}
              </td>

              <td className="px-5 py-4">
                <LoanStatus
                  status={loan.status}
                  overdue={loan.overdue}
                />
              </td>

              {onReturn && (
                <td className="whitespace-nowrap px-5 py-4">

                  {loan.status === 'BORROWED' ? (
                    <button
                      type="button"
                      disabled={busy}
                      onClick={() => onReturn(loan)}
                      className="rounded-md border
                                 border-slate-300
                                 px-3 py-1.5 text-xs
                                 font-medium text-brand-700
                                 hover:bg-slate-100
                                 disabled:opacity-50"
                    >
                      Return book
                    </button>
                  ) : (
                    <span className="text-slate-400">
                      —
                    </span>
                  )}

                </td>
              )}

            </tr>
          ))}

        </tbody>

      </table>

    </div>
  )
}

export default LoanTable
