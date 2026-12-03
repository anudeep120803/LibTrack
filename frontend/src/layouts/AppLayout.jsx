
import { useState } from 'react'

import {
  NavLink,
  Outlet,
} from 'react-router-dom'

import {
  LibraryBig,
  LayoutDashboard,
  BookOpen,
  Users,
  UsersRound,
  Tags,
  Link2,
  Layers,
  ArrowLeftRight,
  ClipboardList,
  LogOut,
  Menu,
  X,
  CircleUserRound,
} from 'lucide-react'

import useAuth from '../hooks/useAuth'

const ALL_ROLES = [
  'ADMIN',
  'LIBRARIAN',
  'MEMBER',
]

const STAFF_ROLES = [
  'ADMIN',
  'LIBRARIAN',
]

const navigation = [
  {
    label: 'Overview',
    path: '/dashboard',
    icon: LayoutDashboard,
    roles: ALL_ROLES,
  },
  {
    label: 'Books',
    path: '/books',
    icon: BookOpen,
    roles: ALL_ROLES,
  },
  {
    label: 'Authors',
    path: '/authors',
    icon: Users,
    roles: ALL_ROLES,
  },
  {
    label: 'Categories',
    path: '/categories',
    icon: Tags,
    roles: ALL_ROLES,
  },
  {
    label: 'Book relationships',
    path: '/book-relationships',
    icon: Link2,
    roles: STAFF_ROLES,
  },
  {
    label: 'Inventory',
    path: '/inventory',
    icon: Layers,
    roles: STAFF_ROLES,
  },
  {
    label: 'Loans',
    path: '/loans',
    icon: ArrowLeftRight,
    roles: STAFF_ROLES,
  },
  {
    label: 'My loans',
    path: '/my-loans',
    icon: ClipboardList,
    roles: ['MEMBER'],
  },
  {
    label: 'Users',
    path: '/users',
    icon: UsersRound,
    roles: ['ADMIN'],
  },
]

function AppLayout() {
  const {
    user,
    logout,
    hasRole,
  } = useAuth()

  const [mobileOpen, setMobileOpen] =
    useState(false)

  const roleName = hasRole('ADMIN')
    ? 'Administrator'
    : hasRole('LIBRARIAN')
      ? 'Librarian'
      : 'Member'

  const visibleNavigation = navigation.filter(
    (item) => hasRole(...item.roles)
  )

  return (
    <div className="min-h-screen bg-[#f5f6f8]">

      {mobileOpen && (
        <button
          type="button"
          aria-label="Close navigation"
          onClick={() => setMobileOpen(false)}
          className="fixed inset-0 z-30
                     bg-black/40 lg:hidden"
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-40
          flex w-60 flex-col bg-brand-900
          text-white transition-transform
          duration-200 lg:visible lg:translate-x-0
          ${
            mobileOpen
              ? 'visible translate-x-0'
              : 'invisible -translate-x-full'
          }`}
      >

        <div className="flex h-20 shrink-0
                        items-center justify-between
                        border-b border-brand-800
                        px-5">

          <div className="flex items-center gap-3">

            <LibraryBig
              size={27}
              strokeWidth={1.7}
            />

            <div>
              <p className="text-lg font-semibold">
                LibTrack
              </p>

              <p className="text-xs text-slate-300">
                Library management
              </p>
            </div>

          </div>

          <button
            type="button"
            aria-label="Close menu"
            onClick={() => setMobileOpen(false)}
            className="text-slate-300 lg:hidden"
          >
            <X size={21} />
          </button>

        </div>

        <nav
          aria-label="Main navigation"
          className="flex-1 space-y-1
                     overflow-y-auto px-3 py-6"
        >

          <p className="mb-3 px-3 text-xs
                        font-medium uppercase
                        tracking-wider text-slate-400">
            Workspace
          </p>

          {visibleNavigation.map((item) => {
            const Icon = item.icon

            return (
              <NavLink
                key={item.path}
                to={item.path}
                onClick={() => setMobileOpen(false)}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-md
                   px-3 py-2.5 text-sm transition-colors
                   ${
                     isActive
                       ? 'bg-brand-700 font-medium text-white'
                       : 'text-slate-300 hover:bg-brand-800 hover:text-white'
                   }`
                }
              >

                <Icon
                  size={19}
                  strokeWidth={1.7}
                  className="shrink-0"
                />

                {item.label}

              </NavLink>
            )
          })}

        </nav>

        <div className="shrink-0 border-t
                        border-brand-800 p-3">

          <div className="mb-3 flex items-center
                          gap-3 px-3 py-2">

            <CircleUserRound
              size={24}
              className="shrink-0 text-slate-300"
            />

            <div className="min-w-0">

              <p className="text-sm font-medium">
                {roleName}
              </p>

              <p className="truncate text-xs
                            text-slate-400">
                {user.email}
              </p>

            </div>

          </div>

          <button
            type="button"
            onClick={logout}
            className="flex w-full items-center gap-3
                       rounded-md px-3 py-2.5
                       text-sm text-slate-300
                       hover:bg-brand-800
                       hover:text-white"
          >
            <LogOut size={18} />

            Sign out
          </button>

        </div>

      </aside>

      <div className="min-w-0 lg:ml-60">

        <header className="flex h-16 items-center
                           justify-between border-b
                           border-slate-200 bg-white
                           px-4 sm:px-6">

          <div className="flex items-center gap-3">

            <button
              type="button"
              aria-label="Open navigation"
              aria-expanded={mobileOpen}
              onClick={() => setMobileOpen(true)}
              className="rounded-md p-2
                         text-slate-600
                         hover:bg-slate-100 lg:hidden"
            >
              <Menu size={23} />
            </button>

            <p className="text-sm font-medium
                          text-slate-600">
              {roleName} workspace
            </p>

          </div>

          <div className="flex items-center gap-2">

            <CircleUserRound
              size={21}
              className="text-slate-500"
            />

            <span className="hidden max-w-60 truncate
                             text-sm text-slate-600
                             sm:block">
              {user.email}
            </span>

          </div>

        </header>

        <main className="mx-auto max-w-screen-2xl
                         px-4 py-7 sm:px-6 lg:px-8">

          <Outlet />

        </main>

      </div>

    </div>
  )
}

export default AppLayout
