'use client'
import React from 'react'
import { useQuery } from '@tanstack/react-query'
import SelectEntity from './SelectEntity'
import FetchButton from './FetchButton'
import ExportButton from './ExportButton'
import { useEntityStore } from '../stores/useEntityStore'
import { mapMajors } from '../utils/mapMajors'
import { mapRooms } from '../utils/mapRooms'
import { mapUsers } from '../utils/mapUsers'
import { Major } from '../types/Major'
import { User } from '../types/User'
import { Room } from '../types/Room'

const EntityActionsCard = () => {
  const { entitySelected } = useEntityStore()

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

  const { data, isFetching, error, refetch } = useQuery({
    queryKey: ['entity', entitySelected],
    queryFn: fetchSelected,
    enabled: false, // run only when requested
  })

  const handleExport = () => {
    if (!data) return

    const hasContent = Array.isArray(data) ? data.length > 0 : true
    if (!hasContent) return

    const blob = new Blob([JSON.stringify(data, null, 2)], {
      type: 'application/json',
    })
    const url = URL.createObjectURL(blob)
    const anchor = document.createElement('a')
    anchor.href = url
    anchor.download = `${entitySelected || 'entities'}.json`
    anchor.click()
    URL.revokeObjectURL(url)
  }

  const handleFetchButtonClick = () => {
    refetch()
  }

  const renderData = () => {
    if (!data) return null

    switch (entitySelected) {
      case 'majors':
        return (
          <ul className='text-sm text-zinc-800 space-y-1'>
            {data.length > 0 ? (
              (data as Major[]).map((m) => (
                <li key={m.id}>
                  <strong>{m.id} - </strong>
                  <strong>{m.code}</strong> - {m.name} (
                  {m.yearsOfStudy ?? 'n/a'} years)
                </li>
              ))
            ) : (
              <p>Empty</p>
            )}
          </ul>
        )
      case 'users':
        return (
          <ul className='text-sm text-zinc-800 space-y-1'>
            {data.length > 0 ? (
              (data as User[]).map((u) => (
                <li key={u.id}>
                  <strong>{u.id} - </strong>
                  <strong>
                    {u.name} {u.surname}
                  </strong>{' '}
                  ({u.role}) - {u.email}
                </li>
              ))
            ) : (
              <p>Empty</p>
            )}
          </ul>
        )
      case 'rooms':
        return (
          <ul className='text-sm text-zinc-800 space-y-1'>
            {data.length > 0 ? (
              (data as Room[]).map((r) => (
                <li key={r.id}>
                  <strong>{r.id} - </strong>
                  <strong>{r.code}</strong> - {r.location} (
                  {r.capacity ?? 'n/a'} seats)
                </li>
              ))
            ) : (
              <p>Empty</p>
            )}
          </ul>
        )
      default:
        return (
          <pre className='text-xs text-zinc-700 bg-zinc-50 rounded-md p-2 border border-zinc-200 overflow-auto'>
            {JSON.stringify(data, null, 2) == '[]' ? (
              <p>Empty</p>
            ) : (
              JSON.stringify(data, null, 2)
            )}
          </pre>
        )
    }
  }

  return (
    <div className='card' style={{ gap: 16, width: '100%', maxWidth: 440 }}>
      <SelectEntity />
      <div className='actions'>
        <FetchButton onClick={handleFetchButtonClick} />
        <ExportButton
          onClick={handleExport}
          disabled={!data || (Array.isArray(data) && data.length === 0)}
        />
      </div>
      {isFetching && <span className='text-sm text-zinc-500'>Loading...</span>}
      {error && (
        <span className='text-sm text-red-600'>
          Oops! {(error as Error).message}
        </span>
      )}
      {renderData()}
    </div>
  )
}

export default EntityActionsCard
