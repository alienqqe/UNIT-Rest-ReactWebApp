'use client'

import { useQuery } from '@tanstack/react-query'
import { mapMajors } from './mapMajors'
import { mapRooms } from './mapRooms'
import { mapUsers } from './mapUsers'
import { EntityName } from './useEntityById'
import { Major } from '../types/Major'
import { Room } from '../types/Room'
import { User } from '../types/User'
import type { MajorRaw } from './mapMajors'
import type { UserRaw } from './mapUsers'
import type { RoomRaw } from './mapRooms'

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

  return useQuery<EntitySearchResult>({
    queryKey: ['entitySearch', entity, query],
    queryFn: async () => {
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
    },
    enabled,
  })
}
