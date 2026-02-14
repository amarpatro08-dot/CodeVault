export interface TagResponse {
  id: number
  name: string
}

export interface SnippetResponse {
  id: number
  title: string
  code: string
  language: string
  description: string
  isPublic: boolean
  ownerId: number
  ownerUsername: string
  createdAt: string
  updatedAt: string
  tags: TagResponse[]
  sharedWithUserIds: number[]
  currentVersionId: number | null
}

export interface SnippetVersionResponse {
  id: number
  code: string
  language: string
  versionNumber: number
  commitMessage: string | null
  createdAt: string
}

export interface SnippetRequest {
  title: string
  code: string
  language: string
  description?: string
  isPublic: boolean
  tagNames?: Set<string>
  commitMessage?: string
}
