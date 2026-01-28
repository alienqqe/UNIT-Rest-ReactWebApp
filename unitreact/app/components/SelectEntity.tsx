'use client'
import React, { useMemo } from 'react'
import { useEntityStore } from '../stores/useEntityStore'

const SelectEntity = () => {
  const entities = useMemo(
    () => (process.env.NEXT_PUBLIC_ENTITIES ?? '').split(',').filter(Boolean),
    [],
  )
  const { entitySelected, setEntity } = useEntityStore()

  return (
    <div className='card'>
      <label className='field-label' htmlFor='entity-select'>
        Select entity
      </label>
      <select
        id='entity-select'
        className='field-select'
        value={entitySelected}
        onChange={(e) => setEntity(e.target.value)}
      >
        {entities.map((item) => (
          <option key={item} value={item}>
            {item}
          </option>
        ))}
      </select>
    </div>
  )
}

export default SelectEntity
