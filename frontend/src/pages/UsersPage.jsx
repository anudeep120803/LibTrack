
import { useEffect, useState } from 'react'

import {
  Plus,
  RefreshCw,
  Search,
  ShieldCheck,
  UserCheck,
  UserX,
} from 'lucide-react'

import {
  getUsers,
  createLibrarian,
  updateUserStatus,
} from '../services/adminService'

import PageHeader from '../components/PageHeader'
import Button from '../components/Button'
import StatusMessage from '../components/StatusMessage'
import Pagination from '../components/Pagination'
import ConfirmDialog from '../components/ConfirmDialog'
import UserStatus from '../components/UserStatus'
import UserRole from '../components/UserRole'
import CreateLibrarianForm from '../components/CreateLibrarianForm'

const initialPage = {
  content: [],
  page: 0,
  size: 10,
  totalElements: 0,
  totalPages: 0,
}

const selectClass = `
  rounded-md border border-slate-300
  bg-white px-3 py-2.5 text-sm
  text-slate-600 focus:border-brand-500
  focus:outline-none
`

function UsersPage() {
  const [userPage, setUserPage] =
    useState(initialPage)

  const [page, setPage] = useState(0)
  const [size, setSize] = useState(10)

  const [searchInput, setSearchInput] =
    useState('')

  const [search, setSearch] = useState('')
  const [role, setRole] = useState('')
  const [enabled, setEnabled] = useState('')

  const [sort, setSort] = useState('id:asc')

  const [loading, setLoading] = useState(true)
  const [refresh, setRefresh] = useState(0)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [formOpen, setFormOpen] = useState(false)
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState('')

  const [selectedUser, setSelectedUser] =
    useState(null)

  const [updating, setUpdating] = useState(false)
  const [statusError, setStatusError] = useState('')

  const [sortBy, sortDir] = sort.split(':')

  const busy = saving || updating

  // Retrieve users using server-side pagination
  useEffect(() => {
    const controller = new AbortController()

    getUsers(
      {
        page,
        size,
        sortBy,
        sortDir,
        search,
        role,
        enabled,
      },
      controller.signal
    )
      .then((result) => {
        if (controller.signal.aborted) return

        if (
          !Array.isArray(result.content) ||
          typeof result.totalPages !== 'number' ||
          typeof result.totalElements !== 'number'
        ) {
          throw new Error(
            'Unexpected user response.'
          )
        }

        // Move to a valid page if records have changed
        if (
          result.totalPages > 0 &&
          page >= result.totalPages
        ) {
          setPage(result.totalPages - 1)
          return
        }

        setUserPage(result)
        setError('')
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setError(
            error.response?.data?.message ||
            error.message ||
            'Unable to retrieve user accounts.'
          )
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false)
        }
      })

    return () => controller.abort()
  }, [
    page,
    size,
    sortBy,
    sortDir,
    search,
    role,
    enabled,
    refresh,
  ])

  function reloadUsers() {
    setLoading(true)
    setError('')
    setRefresh((previous) => previous + 1)
  }

  function handleSearch(event) {
    event.preventDefault()

    setSearch(searchInput.trim())
    setPage(0)

    reloadUsers()
  }

  function handleFilterChange(setter, value) {
    setter(value)
    setPage(0)

    reloadUsers()
  }

  function clearFilters() {
    setSearchInput('')
    setSearch('')
    setRole('')
    setEnabled('')
    setSort('id:asc')
    setPage(0)

    reloadUsers()
  }

  function handlePageChange(nextPage) {
    if (nextPage === page) return

    setPage(nextPage)
    reloadUsers()
  }

  function openForm() {
    setFormError('')
    setSuccess('')
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setFormError('')
  }

  async function handleCreateLibrarian(request) {
    if (saving) return

    setSaving(true)
    setFormError('')
    setSuccess('')

    try {
      const createdUser =
        await createLibrarian(request)

      closeForm()

      setSuccess(
        `Librarian account created successfully for ` +
        `${createdUser.fullName}.`
      )

      // Reset filters so the new account is visible
      setSearchInput('')
      setSearch('')
      setRole('LIBRARIAN')
      setEnabled('')
      setSort('id:desc')
      setPage(0)

      reloadUsers()
    } catch (error) {
      setFormError(
        error.response?.data?.message ||
        'Unable to create librarian account.'
      )
    } finally {
      setSaving(false)
    }
  }

  function openStatusDialog(user) {
    if (user.roles.includes('ADMIN')) return

    setSelectedUser(user)
    setStatusError('')
    setSuccess('')
  }

  function closeStatusDialog() {
    if (updating) return

    setSelectedUser(null)
    setStatusError('')
  }

  async function handleStatusUpdate() {
    if (
      !selectedUser ||
      updating ||
      selectedUser.roles.includes('ADMIN')
    ) {
      return
    }

    setUpdating(true)
    setStatusError('')

    try {
      const updatedUser = await updateUserStatus(
        selectedUser.id,
        !selectedUser.enabled
      )

      setSuccess(
        `${updatedUser.fullName}'s account has been ` +
        `${updatedUser.enabled ? 'enabled' : 'disabled'}.`
      )

      setSelectedUser(null)
      reloadUsers()
    } catch (error) {
      setStatusError(
        error.response?.data?.message ||
        'Unable to update account status.'
      )
    } finally {
      setUpdating(false)
    }
  }

  const hasFilters =
    Boolean(search || role || enabled)

  return (
    <>
      <PageHeader
        title="Users"
        description="Manage library accounts, staff and access permissions."
        actions={
          <>
            <Button
              variant="secondary"
              onClick={reloadUsers}
              disabled={
                loading ||
                busy ||
                formOpen ||
                Boolean(selectedUser)
              }
            >
              <RefreshCw
                size={16}
                className={loading ? 'animate-spin' : ''}
              />

              Refresh
            </Button>

            <Button
              onClick={openForm}
              disabled={
                busy ||
                formOpen ||
                loading ||
                Boolean(selectedUser)
              }
            >
              <Plus size={17} />

              Add librarian
            </Button>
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

      {formOpen && (
        <CreateLibrarianForm
          onSubmit={handleCreateLibrarian}
          onCancel={closeForm}
          saving={saving}
          error={formError}
        />
      )}

      <section className="rounded-md border
                          border-slate-200 bg-white">

        {/* Search and filters */}

        <div className="space-y-4 border-b
                        border-slate-200 p-4">

          <div className="flex flex-wrap items-center
                          justify-between gap-3">

            <form
              onSubmit={handleSearch}
              className="flex w-full max-w-xl gap-2"
            >

              <div className="relative min-w-0 flex-1">

                <Search
                  size={18}
                  className="absolute left-3 top-1/2
                             -translate-y-1/2
                             text-slate-400"
                />

                <input
                  type="search"
                  aria-label="Search users"
                  placeholder="Search name or email..."
                  value={searchInput}
                  onChange={(event) =>
                    setSearchInput(event.target.value)
                  }
                  disabled={busy}
                  className="w-full rounded-md border
                             border-slate-300 py-2.5
                             pl-10 pr-3 text-sm
                             focus:border-brand-500
                             focus:outline-none"
                />

              </div>

              <Button
                type="submit"
                variant="secondary"
                disabled={busy || loading}
              >
                Search
              </Button>

            </form>

            {!loading && !error && (
              <p className="text-sm text-slate-500">
                {userPage.totalElements} matching users
              </p>
            )}

          </div>

          <div className="flex flex-wrap
                          items-center gap-3">

            <select
              aria-label="Filter by role"
              value={role}
              onChange={(event) =>
                handleFilterChange(
                  setRole,
                  event.target.value
                )
              }
              disabled={busy}
              className={selectClass}
            >
              <option value="">All roles</option>
              <option value="MEMBER">Member</option>
              <option value="LIBRARIAN">Librarian</option>
              <option value="ADMIN">Administrator</option>
            </select>

            <select
              aria-label="Filter account status"
              value={enabled}
              onChange={(event) =>
                handleFilterChange(
                  setEnabled,
                  event.target.value
                )
              }
              disabled={busy}
              className={selectClass}
            >
              <option value="">All statuses</option>
              <option value="true">Enabled</option>
              <option value="false">Disabled</option>
            </select>

            <select
              aria-label="Sort users"
              value={sort}
              onChange={(event) =>
                handleFilterChange(
                  setSort,
                  event.target.value
                )
              }
              disabled={busy}
              className={selectClass}
            >
              <option value="id:asc">
                Oldest accounts first
              </option>

              <option value="id:desc">
                Newest accounts first
              </option>
            </select>

            <select
              aria-label="Records per page"
              value={size}
              onChange={(event) =>
                handleFilterChange(
                  setSize,
                  Number(event.target.value)
                )
              }
              disabled={busy}
              className={selectClass}
            >
              <option value={5}>5 per page</option>
              <option value={10}>10 per page</option>
              <option value={20}>20 per page</option>
            </select>

            {hasFilters && (
              <button
                type="button"
                onClick={clearFilters}
                disabled={busy}
                className="px-2 text-sm font-medium
                           text-brand-700
                           hover:underline"
              >
                Clear filters
              </button>
            )}

          </div>

        </div>

        {/* Loading and error states */}

        {loading && (
          <div className="p-5">
            <StatusMessage
              message="Loading user accounts..."
            />
          </div>
        )}

        {!loading && error && (
          <div className="p-5">
            <StatusMessage
              type="error"
              message={error}
            />
          </div>
        )}

        {/* User records */}

        {!loading && !error && (
          <>
            {userPage.content.length === 0 ? (
              <div className="p-5">

                <StatusMessage
                  type="empty"
                  message="No users match your search or filters."
                />

              </div>
            ) : (
              <div className="overflow-x-auto">

                <table className="w-full
                                  text-left text-sm">

                  <thead className="border-b
                                    border-slate-200
                                    bg-slate-50
                                    text-slate-500">

                    <tr>
                      {[
                        'User ID',
                        'Full name',
                        'Email address',
                        'Role',
                        'Status',
                        'Actions',
                      ].map((heading) => (
                        <th
                          key={heading}
                          scope="col"
                          className="whitespace-nowrap
                                     px-5 py-3 font-medium"
                        >
                          {heading}
                        </th>
                      ))}
                    </tr>

                  </thead>

                  <tbody className="divide-y
                                    divide-slate-100">

                    {userPage.content.map((user) => {
                      const isAdmin =
                        user.roles.includes('ADMIN')

                      return (
                        <tr
                          key={user.id}
                          className="hover:bg-slate-50"
                        >

                          <td className="px-5 py-4
                                         text-slate-500
                                         tabular-nums">
                            #{user.id}
                          </td>

                          <td className="min-w-44
                                         px-5 py-4
                                         font-medium
                                         text-brand-900">
                            {user.fullName}
                          </td>

                          <td className="min-w-52
                                         px-5 py-4
                                         text-slate-600">
                            {user.email}
                          </td>

                          <td className="px-5 py-4">
                            <UserRole roles={user.roles} />
                          </td>

                          <td className="px-5 py-4">
                            <UserStatus
                              enabled={user.enabled}
                            />
                          </td>

                          <td className="whitespace-nowrap
                                         px-5 py-4">

                            {isAdmin ? (
                              <span className="inline-flex
                                items-center gap-1.5
                                text-xs text-slate-500">

                                <ShieldCheck size={16} />

                                Protected

                              </span>
                            ) : (
                              <button
                                type="button"
                                onClick={() =>
                                  openStatusDialog(user)
                                }
                                disabled={
                                  busy ||
                                  formOpen ||
                                  Boolean(selectedUser)
                                }
                                aria-label={
                                  `${user.enabled ? 'Disable' : 'Enable'} ` +
                                  `${user.fullName}`
                                }
                                className={`inline-flex
                                  items-center gap-1.5
                                  rounded-md border
                                  border-slate-300
                                  px-3 py-1.5 text-xs
                                  font-medium
                                  hover:bg-slate-100
                                  disabled:opacity-50
                                  ${
                                    user.enabled
                                      ? 'text-red-700'
                                      : 'text-emerald-700'
                                  }`}
                              >

                                {user.enabled
                                  ? <UserX size={15} />
                                  : <UserCheck size={15} />}

                                {user.enabled
                                  ? 'Disable'
                                  : 'Enable'}

                              </button>
                            )}

                          </td>

                        </tr>
                      )
                    })}

                  </tbody>

                </table>

              </div>
            )}

            <Pagination
              page={userPage.page}
              size={userPage.size}
              totalPages={userPage.totalPages}
              totalElements={userPage.totalElements}
              onPageChange={handlePageChange}
              disabled={busy}
            />

          </>
        )}

      </section>

      <div className="mt-4 flex items-start
                      gap-2 text-xs text-slate-500">

        <ShieldCheck
          size={16}
          className="shrink-0"
        />

        <p>
          Administrator accounts are protected from
          being disabled. Disabled accounts cannot
          sign in. Existing loan history is preserved.
        </p>

      </div>

      {/* Account status confirmation */}

      {selectedUser && (
        <ConfirmDialog
          title={
            selectedUser.enabled
              ? 'Disable user account'
              : 'Enable user account'
          }
          message={
            selectedUser.enabled
              ? `Disable the account of ${selectedUser.fullName}? ` +
                'This user will no longer be able to sign in.'
              : `Enable the account of ${selectedUser.fullName}? ` +
                'This user will be able to sign in again.'
          }
          onConfirm={handleStatusUpdate}
          onCancel={closeStatusDialog}
          busy={updating}
          confirmLabel={selectedUser.enabled ? "Disable" : "Enable"}
          busyLabel="Updating..."
          variant={selectedUser.enabled ? "danger" : "primary"}
          error={statusError}
        />
      )}

    </>
  )
}

export default UsersPage
