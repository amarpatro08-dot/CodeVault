import { useState, useEffect } from 'react'
import { Link, useParams, useNavigate } from 'react-router-dom'
import Editor from '@monaco-editor/react'
import { useAuth } from '../context/AuthContext'
import VersionHistory from '../components/VersionHistory'
import { getSnippetById, createSnippet, updateSnippet } from '../api/snippets'
import type { SnippetResponse } from '../types/snippet'

const LANGUAGES = [
  { id: 'plaintext', label: 'Plain Text' },
  { id: 'javascript', label: 'JavaScript' },
  { id: 'typescript', label: 'TypeScript' },
  { id: 'java', label: 'Java' },
  { id: 'python', label: 'Python' },
  { id: 'json', label: 'JSON' },
  { id: 'html', label: 'HTML' },
  { id: 'css', label: 'CSS' },
  { id: 'sql', label: 'SQL' },
  { id: 'xml', label: 'XML' },
]

export default function SnippetEditor() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const { user } = useAuth()
  const isEdit = !!id

  const [title, setTitle] = useState('')
  const [code, setCode] = useState('// Start coding...\n')
  const [language, setLanguage] = useState('plaintext')
  const [description, setDescription] = useState('')
  const [tagInput, setTagInput] = useState('')
  const [isPublic, setIsPublic] = useState(false)
  const [commitMessage, setCommitMessage] = useState('')
  const [loading, setLoading] = useState(isEdit)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [viewingVersion, setViewingVersion] = useState(false)
  const [currentVersionId, setCurrentVersionId] = useState<number | null>(null)

  useEffect(() => {
    if (isEdit && id) {
      getSnippetById(Number(id))
        .then((s) => {
          setTitle(s.title)
          setCode(s.code || '')
          setLanguage(s.language || 'plaintext')
          setDescription(s.description || '')
          setTagInput(s.tags?.map((t) => t.name).join(', ') || '')
          setIsPublic(s.isPublic)
          setCurrentVersionId(s.currentVersionId)
        })
        .catch(() => setError('Failed to load snippet'))
        .finally(() => setLoading(false))
    }
  }, [isEdit, id])

  const tags = tagInput
    .split(',')
    .map((t) => t.trim())
    .filter(Boolean)

  const handleSave = async () => {
    if (!title.trim()) {
      setError('Title is required')
      return
    }
    setError('')
    setSaving(true)
    try {
      const data = {
        title: title.trim(),
        code,
        language,
        description: description.trim(),
        isPublic,
        tagNames: new Set(tags),
        commitMessage: commitMessage.trim() || (isEdit ? 'Update' : 'Initial version'),
      }
      if (isEdit && id) {
        await updateSnippet(Number(id), data)
        navigate(`/snippets/${id}`)
      } else {
        const created = await createSnippet(data)
        navigate(`/snippets/${created.id}`)
      }
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'response' in err
          ? (err as { response?: { data?: string } }).response?.data
          : 'Save failed'
      setError(typeof msg === 'string' ? msg : 'Save failed')
    } finally {
      setSaving(false)
    }
  }

  const handleVersionSelect = (newCode: string, newLang: string) => {
    setCode(newCode)
    setLanguage(newLang)
    setViewingVersion(true)
  }

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-gray-50">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-indigo-600 border-t-transparent" />
      </div>
    )
  }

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
              to="/snippets"
              className="rounded border border-gray-300 px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50"
            >
              Back to Snippets
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-4">
        <div className="flex gap-4">
          <div className="flex-1 space-y-4">
            {error && (
              <div className="rounded-md bg-red-50 px-4 py-3 text-sm text-red-700">{error}</div>
            )}

            <div className="rounded-lg border border-gray-200 bg-white p-4">
              <input
                type="text"
                placeholder="Snippet title"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                className="w-full rounded border border-gray-300 px-3 py-2 text-lg font-medium focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              />
              <textarea
                placeholder="Description (optional)"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={2}
                className="mt-2 w-full rounded border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              />
              <div className="mt-2 flex flex-wrap gap-2">
                <select
                  value={language}
                  onChange={(e) => {
                    setLanguage(e.target.value)
                    setViewingVersion(false)
                  }}
                  className="rounded border border-gray-300 px-3 py-1.5 text-sm focus:border-indigo-500 focus:outline-none"
                >
                  {LANGUAGES.map((l) => (
                    <option key={l.id} value={l.id}>
                      {l.label}
                    </option>
                  ))}
                </select>
                <input
                  type="text"
                  placeholder="Tags (comma-separated)"
                  value={tagInput}
                  onChange={(e) => setTagInput(e.target.value)}
                  className="flex-1 min-w-[120px] rounded border border-gray-300 px-3 py-1.5 text-sm focus:border-indigo-500 focus:outline-none"
                />
                <label className="flex items-center gap-2 text-sm">
                  <input
                    type="checkbox"
                    checked={isPublic}
                    onChange={(e) => setIsPublic(e.target.checked)}
                  />
                  Public
                </label>
              </div>
              {isEdit && (
                <input
                  type="text"
                  placeholder="Commit message (optional)"
                  value={commitMessage}
                  onChange={(e) => setCommitMessage(e.target.value)}
                  className="mt-2 w-full rounded border border-gray-300 px-3 py-1.5 text-sm focus:border-indigo-500 focus:outline-none"
                />
              )}
            </div>

            <div className="rounded-lg border border-gray-200 bg-white overflow-hidden">
              <div className="border-b bg-gray-50 px-3 py-1.5 text-sm text-gray-600">
                Code Editor {viewingVersion && '(viewing past version)'}
              </div>
              <div className="h-[400px]">
                <Editor
                  height="400px"
                  language={language}
                  value={code}
                  onChange={(v) => {
                    setCode(v ?? '')
                    setViewingVersion(false)
                  }}
                  theme="vs-light"
                  options={{
                    minimap: { enabled: false },
                    fontSize: 14,
                    readOnly: viewingVersion,
                    wordWrap: 'on',
                  }}
                />
              </div>
            </div>

            <button
              type="button"
              onClick={handleSave}
              disabled={saving}
              className="rounded-md bg-indigo-600 px-6 py-2 font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {saving ? 'Saving...' : isEdit ? 'Save' : 'Create Snippet'}
            </button>
          </div>

          {isEdit && id && (
            <div className="w-64 shrink-0">
              <VersionHistory
                snippetId={Number(id)}
                currentVersionId={currentVersionId}
                onSelectVersion={handleVersionSelect}
                isReadOnly={viewingVersion}
              />
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
