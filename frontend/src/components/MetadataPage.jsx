import { useEffect, useState } from 'react'

import {
  Plus,
  Search,
  Pencil,
  Trash2,
  RefreshCw,
} from 'lucide-react'

import useAuth from '../hooks/useAuth'

import PageHeader from './PageHeader'
import Button from './Button'
import StatusMessage from './StatusMessage'
import MetadataForm from './MetadataForm'
import ConfirmDialog from './ConfirmDialog'
import Pagination from './Pagination'

const PAGE_SIZE = 10

function MetadataPage({ config }) {
  const { hasRole } = useAuth()

  const canManage = hasRole('ADMIN', 'LIBRARIAN')

  const canDelete = hasRole(
    ...config.deleteRoles
  )

  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [refresh, setRefresh] = useState(0)

  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)

  const [formOpen, setFormOpen] = useState(false)
  const [editingItem, setEditingItem] = useState(null)
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState('')

  const [deletingItem, setDeletingItem] = useState(null)
  const [deleting, setDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState('')

  useEffect(() => {
    const controller = new AbortController()

    config.getItems(controller.signal)
      .then((result) => {
        if (controller.signal.aborted) {
          return
        }

        const records = Array.isArray(result)
          ? result
          : result?.content

        if (!Array.isArray(records)) {
          throw new Error('Unexpected API response.')
        }

        if (
          !Array.isArray(result) &&
          result.totalPages > 1
        ) {
          throw new Error(
            'This endpoint requires server-side pagination.'
          )
        }

        setItems(records)
        setError('')
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setItems([])

          setError(
            error.response?.data?.message ||
            error.message ||
            `Unable to retrieve ${config.plural}.`
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [config, refresh])

  function reloadItems() {
    setLoading(true)
    setError('')
    setRefresh((previous) => previous + 1)
  }

  function openForm(item = null) {
    setEditingItem(item)
    setFormError('')
    setSuccess('')
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setEditingItem(null)
    setFormError('')
  }

  async function handleSave(form) {
    if (!canManage) {
      return
    }

    setSaving(true)
    setFormError('')

    try {
      if (editingItem) {
        await config.updateItem(
          editingItem.id,
          form
        )

        setSuccess(
          `${config.label} updated successfully.`
        )
      } else {
        await config.createItem(form)

        setSuccess(
          `${config.label} created successfully.`
        )
      }

      closeForm()
      setPage(0)
      reloadItems()
    } catch (error) {
      setFormError(
        error.response?.data?.message ||
        `Unable to save ${config.singular}.`
      )
    } finally {
      setSaving(false)
    }
  }

  function openDeleteDialog(item) {
    setDeletingItem(item)
    setDeleteError('')
    setSuccess('')
  }

  function closeDeleteDialog() {
    setDeletingItem(null)
    setDeleteError('')
  }

  async function handleDelete() {
    if (!deletingItem || !canDelete) {
      return
    }

    setDeleting(true)
    setDeleteError('')

    try {
      await config.deleteItem(deletingItem.id)

      setSuccess(
        `${config.label} deleted successfully.`
      )

      closeDeleteDialog()
      setPage(0)
      reloadItems()
    } catch (error) {
      setDeleteError(
        error.response?.data?.message ||
        `Unable to delete ${config.singular}.`
      )
    } finally {
      setDeleting(false)
    }
  }

  const normalizedSearch =
    search.trim().toLowerCase()

  const filteredItems = items
    .filter((item) => {
      const name = item.name || ''

      const description =
        item[config.textField] || ''

      return (
        name.toLowerCase().includes(normalizedSearch) ||
        description.toLowerCase().includes(normalizedSearch)
      )
    })
    .sort((first, second) =>
      first.name.localeCompare(second.name)
    )

  const totalPages = Math.ceil(
    filteredItems.length / PAGE_SIZE
  )

  const currentPage = Math.min(
    page,
    Math.max(0, totalPages - 1)
  )

  const visibleItems = filteredItems.slice(
    currentPage * PAGE_SIZE,
    (currentPage + 1) * PAGE_SIZE
  )

  const busy = saving || deleting

  return (
    <>
      <PageHeader
        title={config.title}
        description={config.description}
        actions={
          <>
            <Button
              variant="secondary"
              onClick={reloadItems}
              disabled={loading || busy}
            >
              <RefreshCw
                size={16}
                className={loading ? 'animate-spin' : ''}
              />

              Refresh
            </Button>

            {canManage && (
              <Button
                onClick={() => openForm()}
                disabled={busy || formOpen}
              >
                <Plus size={17} />

                Add {config.singular}
              </Button>
            )}
          </>
        }
      />

      {success && (
        <div className="mb-5">
          <StatusMessage
            type="success"
            message={success}
          />
        </div>
      )}

      {formOpen && canManage && (
        <MetadataForm
          key={editingItem?.id ?? 'new'}
          item={editingItem}
          config={config}
          onSubmit={handleSave}
          onCancel={closeForm}
          saving={saving}
          error={formError}
        />
      )}

      <section className="rounded-md border
                          border-slate-200 bg-white">

        <div className="flex flex-wrap items-center
                        justify-between gap-3
                        border-b border-slate-200 p-4">

          <div className="relative w-full max-w-md">

            <Search
              size={17}
              className="absolute left-3 top-1/2
                         -translate-y-1/2 text-slate-400"
            />

            <input
              type="search"
              aria-label={`Search ${config.plural}`}
              value={search}
              onChange={(event) => {
                setSearch(event.target.value)
                setPage(0)
              }}
              placeholder={`Search ${config.plural}...`}
              className="w-full rounded-md border
                         border-slate-300 py-2.5
                         pl-9 pr-3 text-sm
                         focus:border-brand-500
                         focus:outline-none"
            />

          </div>

          {!loading && !error && (
            <p className="text-sm text-slate-500">
              {filteredItems.length} {config.plural}
            </p>
          )}

        </div>

        {loading && (
          <div className="p-4">
            <StatusMessage
              message={`Loading ${config.plural}...`}
            />
          </div>
        )}

        {error && (
          <div className="p-4">
            <StatusMessage
              type="error"
              message={error}
            />
          </div>
        )}

        {!loading && !error &&
          visibleItems.length === 0 && (

          <div className="p-4">
            <StatusMessage
              type="empty"
              message={`No ${config.plural} found.`}
            />
          </div>

        )}

        {!loading && !error &&
          visibleItems.length > 0 && (

          <div className="overflow-x-auto">

            <table className="w-full text-left text-sm">

              <thead className="border-b border-slate-200
                                bg-slate-50 text-slate-500">

                <tr>

                  <th
                    scope="col"
                    className="px-5 py-3 font-medium"
                  >
                    Name
                  </th>

                  <th
                    scope="col"
                    className="px-5 py-3 font-medium"
                  >
                    {config.textLabel}
                  </th>

                  {(canManage || canDelete) && (
                    <th
                      scope="col"
                      className="w-28 px-5 py-3 font-medium"
                    >
                      Actions
                    </th>
                  )}

                </tr>

              </thead>

              <tbody className="divide-y divide-slate-100">

                {visibleItems.map((item) => (

                  <tr
                    key={item.id}
                    className="hover:bg-slate-50"
                  >

                    <td className="min-w-44 px-5 py-4
                                   font-medium text-brand-900">
                      {item.name}
                    </td>

                    <td className="min-w-64 px-5 py-4
                                   text-slate-500">

                      <p
                        className="line-clamp-3"
                        title={item[config.textField]}
                      >
                        {item[config.textField] || '—'}
                      </p>

                    </td>

                    {(canManage || canDelete) && (

                      <td className="px-5 py-4">

                        <div className="flex items-center gap-1">

                          {canManage && (
                            <button
                              type="button"
                              title={`Edit ${config.singular}`}
                              aria-label={`Edit ${item.name}`}
                              disabled={busy}
                              onClick={() => openForm(item)}
                              className="rounded-md p-2
                                         text-slate-500
                                         hover:bg-slate-100
                                         hover:text-brand-700
                                         disabled:opacity-50"
                            >
                              <Pencil size={16} />
                            </button>
                          )}

                          {canDelete && (
                            <button
                              type="button"
                              title={`Delete ${config.singular}`}
                              aria-label={`Delete ${item.name}`}
                              disabled={busy || formOpen}
                              onClick={() =>
                                openDeleteDialog(item)
                              }
                              className="rounded-md p-2
                                         text-slate-500
                                         hover:bg-red-50
                                         hover:text-red-700
                                         disabled:opacity-50"
                            >
                              <Trash2 size={16} />
                            </button>
                          )}

                        </div>

                      </td>

                    )}

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        )}

        {!loading && !error && (
          <Pagination
            page={currentPage}
            size={PAGE_SIZE}
            totalPages={totalPages}
            totalElements={filteredItems.length}
            disabled={busy}
            onPageChange={setPage}
          />
        )}

      </section>

      {deletingItem && (
        <ConfirmDialog
          title={`Delete ${config.singular}`}
          message={`Are you sure you want to delete
            "${deletingItem.name}"? This action cannot
            be undone. Existing book relationships
            may prevent deletion.`}
          onConfirm={handleDelete}
          onCancel={closeDeleteDialog}
          busy={deleting}
          error={deleteError}
        />
      )}

    </>
  )
}

export default MetadataPage