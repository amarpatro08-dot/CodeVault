import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getMySnippets } from '../api/snippets'
import type { SnippetResponse } from '../types/snippet'

export default function Dashboard() {
  const { user, logout } = useAuth()
  const [snippets, setSnippets] = useState<SnippetResponse[]>([])

  useEffect(() => {
    getMySnippets().then(setSnippets).catch(() => setSnippets([]))
  }, [])

  const recent = snippets.slice(0, 5)

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="border-b bg-white shadow-sm">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4">
          <Link to="/dashboard" className="text-2xl font-bold text-indigo-600">
            CodeVault
          </Link>
          <div className="flex items-center gap-4">
            <span className="text-sm text-gray-600">{user?.username}</span>
            <button
              onClick={logout}
              className="rounded-md border border-gray-300 px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50"
            >
              Logout
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-4 py-8">
        <h2 className="text-xl font-semibold text-gray-800">Welcome, {user?.username}</h2>
        <p className="mt-2 text-gray-600">Manage your code snippets and collaborate with others.</p>
        <div className="mt-6 flex gap-4">
          <Link
            to="/snippets"
            className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
          >
            My Snippets
          </Link>
          <Link
            to="/snippets/new"
            className="rounded-md border border-indigo-600 px-4 py-2 text-sm font-medium text-indigo-600 hover:bg-indigo-50"
          >
            New Snippet
          </Link>
        </div>

        {recent.length > 0 && (
          <div className="mt-8">
            <h3 className="text-lg font-medium text-gray-800">Recent Snippets</h3>
            <div className="mt-4 space-y-2">
              {recent.map((s) => (
                <Link
                  key={s.id}
                  to={`/snippets/${s.id}`}
                  className="block rounded-lg border border-gray-200 bg-white p-4 shadow-sm hover:border-indigo-300"
                >
                  <span className="font-medium text-gray-900">{s.title}</span>
                  <span className="ml-2 text-sm text-gray-500">{s.language}</span>
                </Link>
              ))}
            </div>
            <Link to="/snippets" className="mt-2 inline-block text-sm text-indigo-600 hover:underline">
              View all snippets
            </Link>
          </div>
        )}
      </main>
    </div>
  )
}
