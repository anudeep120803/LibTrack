import { useState } from 'react'
import { Search } from 'lucide-react'

function RelationshipSelector({
  title,
  items = [],
  selectedIds = [],
  onChange,
  disabled = false,
  maxSelection = 50,
}) {
  const [search, setSearch] = useState('')

  const filteredItems = items
    .filter((item) =>
      item.name.toLowerCase().includes(
        search.trim().toLowerCase()
      )
    )
    .sort((first, second) =>
      first.name.localeCompare(second.name)
    )

  function toggleSelection(id) {
    if (selectedIds.includes(id)) {
      onChange(
        selectedIds.filter(
          (selectedId) => selectedId !== id
        )
      )

      return
    }

    if (selectedIds.length >= maxSelection) {
      return
    }

    onChange([...selectedIds, id])
  }

  return (
    <section className="rounded-md border
                        border-slate-200 bg-white">

      <div className="flex items-center
                      justify-between gap-3
                      border-b border-slate-200
                      px-5 py-4">

        <h2 className="font-semibold text-brand-900">
          {title}
        </h2>

        <span className="text-xs text-slate-500">
          {selectedIds.length} selected
        </span>

      </div>

      <div className="p-4">

        <div className="relative mb-4">

          <Search
            size={17}
            className="absolute left-3 top-1/2
                       -translate-y-1/2
                       text-slate-400"
          />

          <input
            type="search"
            aria-label={`Search ${title.toLowerCase()}`}
            placeholder={`Search ${title.toLowerCase()}...`}
            value={search}
            onChange={(event) =>
              setSearch(event.target.value)
            }
            className="w-full rounded-md border
                       border-slate-300 py-2.5
                       pl-9 pr-3 text-sm
                       focus:border-brand-500
                       focus:outline-none"
          />

        </div>

        <div className="max-h-72 min-h-40
                        space-y-1 overflow-y-auto">

          {filteredItems.length === 0 && (
            <p className="py-6 text-center
                          text-sm text-slate-500">
              No matching records.
            </p>
          )}

          {filteredItems.map((item) => {
            const selected =
              selectedIds.includes(item.id)

            const limitReached =
              !selected &&
              selectedIds.length >= maxSelection

            return (
              <label
                key={item.id}
                className={`flex cursor-pointer
                  items-center gap-3 rounded-md
                  border px-3 py-3 text-sm
                  ${
                    selected
                      ? 'border-brand-200 bg-brand-50'
                      : 'border-transparent hover:bg-slate-50'
                  }`}
              >

                <input
                  type="checkbox"
                  checked={selected}
                  disabled={disabled || limitReached}
                  onChange={() =>
                    toggleSelection(item.id)
                  }
                  className="h-4 w-4 shrink-0
                             accent-brand-700"
                />

                <span className="text-slate-700">
                  {item.name}
                </span>

              </label>
            )
          })}

        </div>

        <div className="mt-4 flex items-center
                        justify-between gap-2
                        border-t border-slate-100
                        pt-3">

          <span className="text-xs text-slate-500">
            Maximum {maxSelection} selections
          </span>

          <button
            type="button"
            disabled={
              disabled || selectedIds.length === 0
            }
            onClick={() => onChange([])}
            className="text-xs font-medium
                       text-brand-700 hover:underline
                       disabled:opacity-40"
          >
            Clear selection
          </button>

        </div>

      </div>

    </section>
  )
}

export default RelationshipSelector