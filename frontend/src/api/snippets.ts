import api from './axios'
import type { SnippetResponse, SnippetVersionResponse, SnippetRequest } from '../types/snippet'

export async function getMySnippets(): Promise<SnippetResponse[]> {
  const res = await api.get<SnippetResponse[]>('/snippets/my')
  return res.data
}

export async function getSharedSnippets(): Promise<SnippetResponse[]> {
  const res = await api.get<SnippetResponse[]>('/snippets/shared')
  return res.data
}

export async function getPublicSnippets(): Promise<SnippetResponse[]> {
  const res = await api.get<SnippetResponse[]>('/snippets/public')
  return res.data
}

export async function getSnippetById(id: number): Promise<SnippetResponse> {
  const res = await api.get<SnippetResponse>(`/snippets/${id}`)
  return res.data
}

export async function getVersions(snippetId: number): Promise<SnippetVersionResponse[]> {
  const res = await api.get<SnippetVersionResponse[]>(`/snippets/${snippetId}/versions`)
  return res.data
}

export async function getVersion(
  snippetId: number,
  versionId: number
): Promise<SnippetVersionResponse> {
  const res = await api.get<SnippetVersionResponse>(
    `/snippets/${snippetId}/versions/${versionId}`
  )
  return res.data
}

export async function createSnippet(data: SnippetRequest): Promise<SnippetResponse> {
  const payload = {
    ...data,
    tagNames: data.tagNames ? Array.from(data.tagNames) : [],
  }
  const res = await api.post<SnippetResponse>('/snippets', payload)
  return res.data
}

export async function updateSnippet(
  id: number,
  data: SnippetRequest
): Promise<SnippetResponse> {
  const payload = {
    ...data,
    tagNames: data.tagNames ? Array.from(data.tagNames) : [],
  }
  const res = await api.put<SnippetResponse>(`/snippets/${id}`, payload)
  return res.data
}

export async function deleteSnippet(id: number): Promise<void> {
  await api.delete(`/snippets/${id}`)
}
