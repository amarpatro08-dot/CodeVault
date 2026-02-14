import { useEffect, useState } from 'react'
import { getVersions } from '../api/snippets'
import type { SnippetVersionResponse } from '../types/snippet'

interface Props {
  snippetId: number
  currentVersionId: number | null
  onSelectVersion: (code: string, language: string) => void
  isReadOnly: boolean
}

export default function VersionHistory({ snippetId, currentVersionId, onSelectVersion, isReadOnly }: Props) {
  const [versions, setVersions] = useState<SnippetVersionResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [selectedId, setSelectedId] = useState<number | null>(currentVersionId)

  useEffect(() => {
    getVersions(snippetId).then(setVersions).catch(() => setVersions([])).finally(() => setLoading(false))
  }, [snippetId])

  useEffect(() => {
    setSelectedId(currentVersionId)
  }, [currentVersionId])

  const handleClick = (v: SnippetVersionResponse) => {
    setSelectedId(v.id)
    onSelectVersion(v.code, v.language)
  }

  if (loading) return <div className="rounded-lg border bg-white p-4"><h3 className="text-sm font-semibold">Version History</h3><p className="mt-2 text-sm text-gray-500">Loading...</p></div>
  if (versions.length === 0) return <div className="rounded-lg border bg-white p-4"><h3 className="text-sm font-semibold">Version History</h3><p className="mt-2 text-sm text-gray-500">No versions.</p></div>

  return (
    <div className="rounded-lg border bg-white p-4">
      <h3 className="text-sm font-semibold">Version History</h3>
      {isReadOnly && <p className="mt-1 text-xs text-amber-600">Viewing past version</p>}
      <ul className="mt-3 max-h-64 space-y-2 overflow-y-auto">
        {versions.map((v) => (
          <li key={v.id}>
            <button type="button" onClick={() => handleClick(v)} className={`w-full rounded px-3 py-2 text-left text-sm ${selectedId === v.id ? 'bg-indigo-100' : 'hover:bg-gray-100'}`}>
              <span className="font-medium">v{v.versionNumber}</span>
              <span className="ml-2 text-xs text-gray-500">{new Date(v.createdAt).toLocaleDateString()}</span>
              {v.commitMessage && <p className="mt-1 truncate text-xs text-gray-500">{v.commitMessage}</p>}
            </button>
          </li>
        ))}
      </ul>
    </div>
  )
}
