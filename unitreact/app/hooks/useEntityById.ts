'use client'

import { useQuery } from '@tanstack/react-query'
import { mapMajors } from '../utils/mapMajors'
import { mapRooms } from '../utils/mapRooms'
import { mapUsers } from '../utils/mapUsers'
import { EntityByIdResult } from '../types/EntityByIdResult'
import { EntityName } from '../types/EntityName'
import type { MajorRaw } from '../utils/mapMajors'
import type { UserRaw } from '../utils/mapUsers'
import type { RoomRaw } from '../utils/mapRooms'

const mapEntityByType = (
  entity: EntityName,
  raw: unknown,
): EntityByIdResult => {
  const normalized = Array.isArray(raw) ? raw[0] : raw
  if (!normalized) return null

  switch (entity) {
    case 'majors':
      return mapMajors([normalized as MajorRaw])[0]
    case 'users':
      return mapUsers([normalized as UserRaw])[0]
    case 'rooms':
      return mapRooms([normalized as RoomRaw])[0]
    default:
      return normalized as Record<string, unknown>
  }
}

// fetch an entity by id
export const useEntityById = (entity: EntityName, id?: string | number) => {
  const baseUrl = process.env.NEXT_PUBLIC_BACKEND_URL ?? ''
  const enabled = Boolean(baseUrl && entity && id !== undefined && id !== '')

  const fetchEntityById = async () => {
    if (!baseUrl) throw new Error('Missing NEXT_PUBLIC_BACKEND_URL')
    if (id === undefined || id === '') throw new Error('Missing entity id')

    const res = await fetch(
      `${baseUrl}/${entity}/${encodeURIComponent(String(id))}`,
    )

    if (!res.ok) {
      throw new Error(`Failed to fetch ${entity} with id ${id}`)
    }

    const raw = await res.json()
    return mapEntityByType(entity, raw)
  }

  return useQuery<EntityByIdResult>({
    queryKey: ['entityById', entity, id],
    queryFn: fetchEntityById,
    enabled,
  })
}
