function LoanHistoryTable({ loans = [] }) {
  function formatDate(value) {
    if (!value) {
      return '—'
    }

    return new Date(value).toLocaleDateString(
      'en-IN',
      {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
      }
    )
  }

  return (
    <section className="rounded-md border
                        border-slate-200 bg-white">

      <div className="border-b border-slate-200 px-5 py-4">
        <h2 className="font-semibold">
          Recent borrowing history
        </h2>
      </div>

      {loans.length === 0 ? (
        <p className="px-5 py-8 text-center text-slate-500">
          No borrowing history available.
        </p>
      ) : (
        <div className="overflow-x-auto">

          <table className="w-full text-left text-sm">

            <thead className="border-b border-slate-200
                              bg-slate-50 text-slate-500">

              <tr>
                {[
                  'Book',
                  'Copy code',
                  'Borrowed',
                  'Due date',
                  'Status',
                ].map((heading) => (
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
                  <td className="px-5 py-4 font-medium">
                    {loan.bookTitle}
                  </td>

                  <td className="whitespace-nowrap px-5 py-4">
                    {loan.copyCode}
                  </td>

                  <td className="whitespace-nowrap px-5 py-4">
                    {formatDate(loan.borrowedAt)}
                  </td>

                  <td className="whitespace-nowrap px-5 py-4">
                    {formatDate(loan.dueAt)}
                  </td>

                  <td className="px-5 py-4">

                    <span className={`text-xs font-medium
                      ${
                        loan.overdue
                          ? 'text-red-700'
                          : loan.status === 'RETURNED'
                            ? 'text-emerald-700'
                            : 'text-amber-700'
                      }`}
                    >
                      {loan.overdue
                        ? 'Overdue'
                        : loan.status === 'RETURNED'
                          ? 'Returned'
                          : loan.status === 'BORROWED'
                            ? 'Borrowed'
                            : loan.status}
                    </span>

                  </td>

                </tr>
              ))}

            </tbody>

          </table>

        </div>
      )}

    </section>
  )
}

export default LoanHistoryTable