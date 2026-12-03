import {
  ChevronLeft,
  ChevronRight,
} from 'lucide-react'

import Button from './Button'

function Pagination({
  page,
  size,
  totalPages,
  totalElements,
  onPageChange,
  disabled = false,
}) {
  const firstRecord = totalElements === 0
    ? 0
    : page * size + 1

  const lastRecord = Math.min(
    (page + 1) * size,
    totalElements
  )

  return (
    <div className="flex flex-wrap items-center
                    justify-between gap-3
                    border-t border-slate-200
                    px-4 py-3">

      <p className="text-sm text-slate-500">
        Showing {firstRecord}–{lastRecord} of{' '}
        {totalElements} records
      </p>

      <div className="flex items-center gap-2">

        <Button
          variant="secondary"
          aria-label="Previous page"
          disabled={disabled || page === 0}
          onClick={() => onPageChange(page - 1)}
          className="px-2.5"
        >
          <ChevronLeft size={17} />
        </Button>

        <span className="px-2 text-sm text-slate-600">
          Page {totalPages === 0 ? 0 : page + 1}
          {' '}of {totalPages}
        </span>

        <Button
          variant="secondary"
          aria-label="Next page"
          disabled={
            disabled ||
            page + 1 >= totalPages
          }
          onClick={() => onPageChange(page + 1)}
          className="px-2.5"
        >
          <ChevronRight size={17} />
        </Button>

      </div>

    </div>
  )
}

export default Pagination