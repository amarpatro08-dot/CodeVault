import api from './axios'
import type { TagResponse } from '../types/snippet'

export async function getAllTags(): Promise<TagResponse[]> {
  const res = await api.get<TagResponse[]>('/tags')
  return res.data
}
