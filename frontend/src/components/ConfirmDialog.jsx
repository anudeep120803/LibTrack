import { useEffect, useRef } from 'react'

import Button from './Button'
import StatusMessage from './StatusMessage'

function ConfirmDialog({
  title,
  message,
  onConfirm,
  onCancel,
  busy = false,
  error,
}) {
  const dialogRef = useRef(null)

  useEffect(() => {
    const dialog = dialogRef.current

    if (dialog && !dialog.open) {
      dialog.showModal()
    }

    return () => {
      if (dialog?.open) {
        dialog.close()
      }
    }
  }, [])

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby="confirm-dialog-title"
      aria-describedby="confirm-dialog-message"
      onCancel={(event) => {
        event.preventDefault()

        if (!busy) {
          onCancel()
        }
      }}
      className="m-auto w-[calc(100%-2rem)]
                 max-w-md rounded-lg border
                 border-slate-200 bg-white p-0
                 shadow-lg backdrop:bg-black/40"
    >

      <div className="p-6">

        <h2
          id="confirm-dialog-title"
          className="text-lg font-semibold text-brand-900"
        >
          {title}
        </h2>

        <p
          id="confirm-dialog-message"
          className="mt-3 text-sm leading-relaxed text-slate-600"
        >
          {message}
        </p>

        {error && (
          <div className="mt-4">
            <StatusMessage
              type="error"
              message={error}
            />
          </div>
        )}

        <div className="mt-6 flex justify-end gap-2">

          <Button
            autoFocus
            variant="secondary"
            onClick={onCancel}
            disabled={busy}
          >
            Cancel
          </Button>

          <Button
            variant="danger"
            onClick={onConfirm}
            disabled={busy}
          >
            {busy ? 'Deleting...' : 'Delete'}
          </Button>

        </div>

      </div>

    </dialog>
  )
}

export default ConfirmDialog