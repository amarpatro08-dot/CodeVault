import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getMySnippets, getSharedSnippets } from '../api/snippets'
import { getAllTags } from '../api/tags'
import type { SnippetResponse } from '../types/snippet'
import type { TagResponse } from '../types/snippet'

type Tab = 'mine' | 'shared'

export default function SnippetList() {
  const { user } = useAuth()
  const [snippets, setSnippets] = useState<SnippetResponse[]>([])
  const [tags, setTags] = useState<TagResponse[]>([])
  const [tab, setTab] = useState<Tab>('mine')
  const [search, setSearch] = useState('')
  const [selectedTag, setSelectedTag] = useState<string>('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    setLoading(true)
    if (tab === 'mine') {
      getMySnippets().then(setSnippets).catch(() => setSnippets([])).finally(() => setLoading(false))
    } else {
      getSharedSnippets().then(setSnippets).catch(() => setSnippets([])).finally(() => setLoading(false))
    }
  }, [tab])

  useEffect(() => {
    getAllTags().then(setTags).catch(() => setTags([]))
  }, [])

  const filtered = snippets.filter((s) => {
    const matchSearch = !search || s.title.toLowerCase().includes(search.toLowerCase())
    const matchTag = !selectedTag || s.tags?.some((t) => t.name === selectedTag)
    return matchSearch && matchTag
  })

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="border-b bg-white shadow-sm">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3">
          <Link to="/dashboard" className="text-xl font-bold text-indigo-600">
            CodeVault
          </Link>
          <div className="flex items-center gap-3">
            <span className="text-sm text-gray-600">{user?.username}</span>
            <Link
              to="/snippets/new"
              className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
            >
              New Snippet
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-6">
        <div className="mb-4 flex gap-4">
          <button
            type="button"
            onClick={() => setTab('mine')}
            className={`rounded px-4 py-2 text-sm font-medium ${
              tab === 'mine' ? 'bg-indigo-600 text-white' : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
            }`}
          >
            My Snippets
          </button>
          <button
            type="button"
            onClick={() => setTab('shared')}
            className={`rounded px-4 py-2 text-sm font-medium ${
              tab === 'shared' ? 'bg-indigo-600 text-white' : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
            }`}
          >
            Shared with Me
          </button>
        </div>

        <div className="mb-4 flex flex-wrap gap-3">
          <input
            type="text"
            placeholder="Search by title..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="rounded border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
          />
          <select
            value={selectedTag}
            onChange={(e) => setSelectedTag(e.target.value)}
            className="rounded border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          >
            <option value="">All tags</option>
            {tags.map((t) => (
              <option key={t.id} value={t.name}>
                {t.name}
              </option>
            ))}
          </select>
        </div>

        {loading ? (
          <div className="flex justify-center py-12">
            <div className="h-8 w-8 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
          </div>
        ) : filtered.length === 0 ? (
          <div className="rounded-lg border border-gray-200 bg-white p-12 text-center">
            <p className="text-gray-600">No snippets found.</p>
            <Link to="/snippets/new" className="mt-4 inline-block text-indigo-600 hover:underline">
              Create your first snippet
            </Link>
          </div>
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {filtered.map((s) => (
              <Link
                key={s.id}
                to={`/snippets/${s.id}`}
                className="rounded-lg border border-gray-200 bg-white p-4 shadow-sm transition hover:border-indigo-300 hover:shadow"
              >
                <h3 className="font-semibold text-gray-900">{s.title}</h3>
                <p className="mt-1 text-xs text-gray-500">{s.language}</p>
                {s.tags && s.tags.length > 0 && (
                  <div className="mt-2 flex flex-wrap gap-1">
                    {s.tags.map((t) => (
                      <span
                        key={t.id}
                        className="rounded bg-gray-100 px-2 py-0.5 text-xs text-gray-600"
                      >
                        {t.name}
                      </span>
                    ))}
                  </div>
                )}
                <p className="mt-2 text-xs text-gray-400">
                  {new Date(s.updatedAt).toLocaleDateString()}
                  {tab === 'shared' && ` · by ${s.ownerUsername}`}
                </p>
              </Link>
            ))}
          </div>
        )}
      </main>
    </div>
  )
}
