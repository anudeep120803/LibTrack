import {
  CircleAlert,
  CheckCircle2,
  LoaderCircle,
  Inbox,
} from 'lucide-react'

function StatusMessage({
  type = 'loading',
  message,
}) {
  const configurations = {
    loading: {
      icon: LoaderCircle,
      style: 'border-slate-200 bg-white text-slate-500',
    },

    error: {
      icon: CircleAlert,
      style: 'border-red-200 bg-red-50 text-red-700',
    },

    success: {
      icon: CheckCircle2,
      style: 'border-emerald-200 bg-emerald-50 text-emerald-800',
    },

    empty: {
      icon: Inbox,
      style: 'border-slate-200 bg-white text-slate-500',
    },
  }

  const configuration = configurations[type]
  const Icon = configuration.icon

  return (
    <div
      role={type === 'error' ? 'alert' : 'status'}
      className={`flex items-center gap-3 rounded-md
        border px-4 py-4 text-sm ${configuration.style}`}
    >
      <Icon
        size={19}
        className={`shrink-0 ${
          type === 'loading' ? 'animate-spin' : ''
        }`}
      />

      <p>{message}</p>
    </div>
  )
}

export default StatusMessage