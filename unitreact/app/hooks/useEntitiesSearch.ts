'use client'

import { useQuery } from '@tanstack/react-query'
import { mapMajors } from '../utils/mapMajors'
import { mapRooms } from '../utils/mapRooms'
import { mapUsers } from '../utils/mapUsers'
import { EntityName } from '../types/EntityName'
import { Major } from '../types/Major'
import { Room } from '../types/Room'
import { User } from '../types/User'
import type { MajorRaw } from '../utils/mapMajors'
import type { UserRaw } from '../utils/mapUsers'
import type { RoomRaw } from '../utils/mapRooms'

export type EntitySearchItem = Major | User | Room | Record<string, unknown>
export type EntitySearchResult = EntitySearchItem[]

const mapResults = (entity: EntityName, raw: unknown): EntitySearchResult => {
  if (!Array.isArray(raw)) return []

  switch (entity) {
    case 'majors':
      return mapMajors(raw as MajorRaw[])
    case 'users':
      return mapUsers(raw as UserRaw[])
    case 'rooms':
      return mapRooms(raw as RoomRaw[])
    default:
      return raw as Record<string, unknown>[]
  }
}

export const useEntitiesSearch = (entity: EntityName, query: string) => {
  const baseUrl = process.env.NEXT_PUBLIC_BACKEND_URL ?? ''
  const enabled = Boolean(baseUrl && entity && query.trim() !== '')

  const searchEntity = async () => {
    if (!baseUrl) throw new Error('Missing NEXT_PUBLIC_BACKEND_URL')
    if (!query.trim()) return []

    const res = await fetch(
      `${baseUrl}/${entity}?q=${encodeURIComponent(query.trim())}`,
    )
    if (!res.ok) {
      throw new Error(`Failed to search ${entity}`)
    }

    const raw = await res.json()
    return mapResults(entity, raw)
  }

  return useQuery<EntitySearchResult>({
    queryKey: ['entitySearch', entity, query],
    queryFn: searchEntity,
    enabled,
  })
}
