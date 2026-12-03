function ConfirmDialog({
  title,
  message,
  onConfirm,
  onCancel,
  busy = false,
  error = '',
  confirmLabel = 'Delete',
  busyLabel = 'Processing...',
  variant = 'danger',
}) {
  const confirmClass =
    variant === 'danger'
      ? 'bg-red-600 hover:bg-red-700'
      : 'bg-brand-700 hover:bg-brand-800'

  return (
    <div className="fixed inset-0 z-50 flex
                    items-center justify-center
                    bg-black/40 p-4">

      <section
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="confirm-dialog-title"
        aria-describedby="confirm-dialog-message"
        className="w-full max-w-md rounded-lg
                   border border-slate-200
                   bg-white p-6 shadow-lg"
      >

        <h2
          id="confirm-dialog-title"
          className="text-lg font-semibold
                     text-brand-900"
        >
          {title}
        </h2>

        <p
          id="confirm-dialog-message"
          className="mt-3 text-sm leading-relaxed
                     text-slate-600"
        >
          {message}
        </p>

        {error && (
          <div
            role="alert"
            className="mt-4 rounded-md border
                       border-red-200 bg-red-50
                       p-3 text-sm text-red-700"
          >
            {error}
          </div>
        )}

        <div className="mt-6 flex justify-end gap-3">

          <button
            type="button"
            onClick={onCancel}
            disabled={busy}
            className="rounded-md border
                       border-slate-300 bg-white
                       px-4 py-2.5 text-sm
                       text-slate-700
                       hover:bg-slate-50
                       disabled:opacity-50"
          >
            Cancel
          </button>

          <button
            type="button"
            onClick={onConfirm}
            disabled={busy}
            className={`rounded-md px-4 py-2.5
              text-sm font-medium text-white
              disabled:cursor-not-allowed
              disabled:opacity-50
              ${confirmClass}`}
          >
            {busy ? busyLabel : confirmLabel}
          </button>

        </div>

      </section>

    </div>
  )
}

export default ConfirmDialog