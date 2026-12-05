
import { useState } from 'react'

import {
  Search,
  UserRound,
  CheckCircle2,
  X,
} from 'lucide-react'

import { searchMembers } from '../services/memberService'

function MemberLookup({
  selectedMember,
  onSelect,
  disabled = false,
}) {
  const [search, setSearch] = useState('')
  const [members, setMembers] = useState([])
  const [loading, setLoading] = useState(false)
  const [searched, setSearched] = useState(false)
  const [error, setError] = useState('')

  async function handleSearch() {
    if (loading || disabled) return

    const keyword = search.trim()

    if (keyword.length < 2) {
      setError('Enter at least two characters.')
      return
    }

    setLoading(true)
    setError('')
    setSearched(false)
    setMembers([])

    try {
      const result = await searchMembers(keyword)

      setMembers(result)
      setSearched(true)
    } catch (error) {
      setError(
        error.response?.data?.message ||
        'Unable to search member accounts.'
      )
    } finally {
      setLoading(false)
    }
  }

  function selectMember(member) {
    onSelect(member)

    setMembers([])
    setSearched(false)
    setError('')
  }

  function clearSelection() {
    onSelect(null)

    setSearch('')
    setMembers([])
    setSearched(false)
    setError('')
  }

  return (
    <div className="space-y-2">

      <label
        htmlFor="member-search"
        className="block text-sm font-medium
                   text-slate-700"
      >
        Library member
      </label>

      {selectedMember ? (
        <div className="flex items-center
                        justify-between gap-3
                        rounded-md border
                        border-emerald-200
                        bg-emerald-50 p-4">

          <div className="flex min-w-0
                          items-start gap-3">

            <CheckCircle2
              size={21}
              className="mt-0.5 shrink-0
                         text-emerald-600"
            />

            <div className="min-w-0">

              <p className="text-sm font-medium
                            text-slate-900">
                {selectedMember.fullName}
              </p>

              <p className="mt-1 break-all
                            text-xs text-slate-600">
                {selectedMember.email}
              </p>

              <p className="mt-1 text-xs text-slate-500">
                Member #{selectedMember.id}
              </p>

            </div>

          </div>

          <button
            type="button"
            disabled={disabled}
            onClick={clearSelection}
            aria-label="Remove selected member"
            className="rounded p-2
                       text-slate-500
                       hover:bg-emerald-100
                       disabled:opacity-50"
          >
            <X size={18} />
          </button>

        </div>
      ) : (
        <>
          <div className="flex flex-wrap gap-2">

            <div className="relative min-w-40 flex-1">

              <Search
                size={17}
                className="absolute left-3 top-1/2
                           -translate-y-1/2
                           text-slate-400"
              />

              <input
                id="member-search"
                type="search"
                value={search}
                onChange={(event) => {
                  setSearch(event.target.value)
                  setError('')
                  setMembers([])
                  setSearched(false)
                }}
                onKeyDown={(event) => {
                  if (event.key === 'Enter') {
                    event.preventDefault()
                    handleSearch()
                  }
                }}
                placeholder="Search name or email..."
                maxLength={254}
                autoComplete="off"
                disabled={disabled || loading}
                className="w-full rounded-md
                           border border-slate-300
                           py-2.5 pl-10 pr-3
                           text-sm
                           focus:border-brand-500
                           focus:outline-none"
              />

            </div>

            <button
              type="button"
              onClick={handleSearch}
              disabled={
                disabled ||
                loading ||
                search.trim().length < 2
              }
              className="rounded-md border
                         border-slate-300
                         bg-white px-4 py-2.5
                         text-sm font-medium
                         text-slate-700
                         hover:bg-slate-50
                         disabled:opacity-50"
            >
              {loading ? 'Searching...' : 'Search'}
            </button>

          </div>

          {error && (
            <p
              role="alert"
              className="text-sm text-red-600"
            >
              {error}
            </p>
          )}

          {searched && members.length === 0 && (
            <p className="rounded-md border
                          border-slate-200
                          bg-slate-50 p-3
                          text-sm text-slate-500">
              No enabled members match your search.
            </p>
          )}

          {members.length > 0 && (
            <div className="max-h-60 overflow-y-auto
                            rounded-md border
                            border-slate-200 bg-white">

              {members.map((member) => (
                <button
                  type="button"
                  key={member.id}
                  disabled={disabled}
                  onClick={() => selectMember(member)}
                  className="flex w-full items-center
                             gap-3 border-b
                             border-slate-100
                             px-4 py-3 text-left
                             last:border-b-0
                             hover:bg-slate-50"
                >

                  <UserRound
                    size={20}
                    className="shrink-0 text-slate-400"
                  />

                  <div className="min-w-0 flex-1">

                    <p className="text-sm font-medium
                                  text-brand-900">
                      {member.fullName}
                    </p>

                    <p className="mt-1 break-all
                                  text-xs text-slate-500">
                      {member.email}
                    </p>

                  </div>

                  <span className="text-xs
                                   text-slate-500">
                    #{member.id}
                  </span>

                </button>
              ))}

            </div>
          )}

          <p className="text-xs text-slate-500">
            Only enabled member accounts are shown.
            Search more specifically to narrow results.
          </p>

        </>
      )}

    </div>
  )
}

export default MemberLookup
