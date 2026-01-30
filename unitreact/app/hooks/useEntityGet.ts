'use client'
import { useQuery } from '@tanstack/react-query'
import { mapMajors } from '../utils/mapMajors'
import { mapRooms } from '../utils/mapRooms'
import { mapUsers } from '../utils/mapUsers'
import { EntityName } from '../types/EntityName'
import { EntityListResult } from '../types/EntityListResult'

export const useEntityGet = (entitySelected: EntityName) => {
  const fetchSelected = async () => {
    const res = await fetch(
      `${process.env.NEXT_PUBLIC_BACKEND_URL}/${entitySelected}`,
    )

    if (!res.ok) {
      throw new Error('Network res was not ok')
    }

    const raw = await res.json()
    switch (entitySelected) {
      case 'majors':
        return mapMajors(raw)
      case 'users':
        return mapUsers(raw)
      case 'rooms':
        return mapRooms(raw)
      default:
        return raw
    }
  }

  return useQuery<EntityListResult>({
    queryKey: ['entity', entitySelected],
    queryFn: fetchSelected,
    enabled: false, // run only when requested
  })
}
