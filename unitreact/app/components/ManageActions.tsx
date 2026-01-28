'use client'
import React, { useMemo, useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import ActionCard from './ActionCard'
import { useEntityById } from '../utils/useEntityById'
import { useEntitiesSearch, EntitySearchItem } from '../utils/useEntitiesSearch'
import { Major } from '../types/Major'
import { User } from '../types/User'
import { Room } from '../types/Room'

type FieldConfig = {
  name: string
  label: string
  placeholder?: string
  type?: string
  options?: { value: string; label: string }[]
}

type FieldMap = Record<string, FieldConfig[]>

const createFields: FieldMap = {
  majors: [
    { name: 'name', label: 'Name', placeholder: 'Name' },
    { name: 'code', label: 'Code', placeholder: 'Code / identifier' },
    {
      name: 'yearsOfStudy',
      label: 'Years of study',
      placeholder: 'Years of study',
      type: 'number',
    },
  ],
  users: [
    { name: 'name', label: 'Name', placeholder: 'First name' },
    { name: 'surname', label: 'Surname', placeholder: 'Last name' },
    { name: 'password', label: 'Password', placeholder: 'Password' },
    {
      name: 'email',
      label: 'Email',
      placeholder: 'user@example.com',
      type: 'email',
    },
    {
      name: 'gender',
      label: 'Gender',
      options: [
        { value: 'MALE', label: 'Male' },
        { value: 'FEMALE', label: 'Female' },
        { value: 'UNKNOWN', label: 'Unknown' },
      ],
    },
    {
      name: 'role',
      label: 'Role',
      options: [
        { value: 'ADMIN', label: 'Admin' },
        { value: 'STUDENT', label: 'Student' },
        { value: 'INSTRUCTOR', label: 'Instructor' },
      ],
    },
    { name: 'birthdate', label: 'Birthdate', type: 'date' },
  ],
  rooms: [
    { name: 'code', label: 'Code', placeholder: 'Room code' },
    { name: 'location', label: 'Location', placeholder: 'Building / floor' },
    {
      name: 'capacity',
      label: 'Capacity',
      placeholder: 'Capacity',
      type: 'number',
    },
  ],
}

const updateFields: FieldMap = {
  majors: [
    { name: 'id', label: 'ID', placeholder: 'ID', type: 'number' },
    ...createFields.majors,
  ],
  users: [
    { name: 'id', label: 'ID', placeholder: 'ID', type: 'number' },
    ...createFields.users,
  ],
  rooms: [
    { name: 'id', label: 'ID', placeholder: 'ID', type: 'number' },
    ...createFields.rooms,
  ],
}

const deleteFields: FieldMap = {
  majors: [{ name: 'id', label: 'ID', placeholder: 'ID', type: 'number' }],
  users: [{ name: 'id', label: 'ID', placeholder: 'ID', type: 'number' }],
  rooms: [{ name: 'id', label: 'ID', placeholder: 'ID', type: 'number' }],
}

const buildDefaults = (fields: FieldConfig[]) => {
  const defaults: Record<string, string> = {}
  for (const field of fields) {
    defaults[field.name] = ''
  }
  return defaults
}

// convert data from inputs to record
const toPayload = (
  fields: FieldConfig[],
  values: Record<string, string>,
  omitKeys: string[] = [],
) => {
  const payload: Record<string, unknown> = {}
  for (const field of fields) {
    if (omitKeys.includes(field.name)) continue
    const raw = values[field.name]
    if (raw === undefined || raw === '') continue

    if (field.type === 'number') {
      const num = Number(raw)
      if (!Number.isNaN(num)) {
        payload[field.name] = num
      }
      continue
    }

    payload[field.name] = raw
  }
  return payload
}

const validateNumberFields = (
  fields: FieldConfig[],
  values: Record<string, string>,
) => {
  for (const field of fields) {
    if (field.type !== 'number') continue
    const raw = values[field.name]
    if (raw === undefined || raw === '') continue
    if (Number.isNaN(Number(raw))) {
      return `${field.label} must be a number`
    }
  }
  return null
}

const validateRequiredFields = (
  fields: FieldConfig[],
  values: Record<string, string>,
) => {
  for (const field of fields) {
    const value = values[field.name]
    if (!value || value.trim() === '') {
      return `${field.label} is required`
    }
  }
  return null
}

const getErrorMessage = (err: unknown) => {
  if (!err) return null
  if (err instanceof Error) return err.message
  if (typeof err === 'string') return err
  return 'Unexpected error'
}

const ManageActions = () => {
  const entities = useMemo(
    () =>
      (process.env.NEXT_PUBLIC_ENTITIES ?? 'majors,users,rooms')
        .split(',')
        .filter(Boolean),
    [],
  )
  const [entity, setEntity] = useState(entities[0] ?? 'majors')
  const [hideSearchResults, setHideSearchResults] = useState(false)
  const [showPassword, setShowPassword] = useState(false)
  const [createValues, setCreateValues] = useState<Record<string, string>>(
    buildDefaults(createFields[entity] ?? []),
  )
  const [createError, setCreateError] = useState('')
  const [createSuccess, setCreateSuccess] = useState('')
  const [updateValues, setUpdateValues] = useState<Record<string, string>>(
    buildDefaults(updateFields[entity] ?? []),
  )
  const [updateError, setUpdateError] = useState('')
  const [updateSuccess, setUpdateSuccess] = useState('')
  const [deleteValues, setDeleteValues] = useState<Record<string, string>>(
    buildDefaults(deleteFields[entity] ?? []),
  )
  const [deleteError, setDeleteError] = useState('')
  const [deleteSuccess, setDeleteSuccess] = useState('')
  const [searchTerm, setSearchTerm] = useState('')
  const baseUrl = process.env.NEXT_PUBLIC_BACKEND_URL ?? ''
  const { data: existingEntity } = useEntityById(entity, updateValues.id)
  const {
    data: searchResults,
    isFetching: isSearching,
    error: searchError,
  } = useEntitiesSearch(entity, searchTerm)

  const handleEntityChange = (nextEntity: string) => {
    setEntity(nextEntity)
    setCreateValues(buildDefaults(createFields[nextEntity] ?? []))
    setUpdateValues(buildDefaults(updateFields[nextEntity] ?? []))
    setDeleteValues(buildDefaults(deleteFields[nextEntity] ?? []))
    setSearchTerm('')
    setCreateError('')
    setCreateSuccess('')
    setUpdateError('')
    setUpdateSuccess('')
    setDeleteError('')
    setDeleteSuccess('')
    setShowPassword(false)
    setHideSearchResults(false)
  }

  const addMissingFieldsForUpdate = (
    payload: Record<string, unknown>,
  ): Record<string, unknown> => {
    if (!existingEntity) return payload
    let rest

    if (entity === 'users') {
      const userPayload = (payload['user'] as Record<string, unknown>) ?? {}

      payload['user'] = { ...userPayload, ...existingEntity }
      rest = payload
    } else {
      rest = { ...existingEntity, ...payload } as Record<string, unknown>
    }

    delete (rest as Record<string, unknown>).id
    return rest
  }

  const handleSelectSearchResult = (item: EntitySearchItem) => {
    const idValue = item?.id
    if (idValue == null) return
    const idString = String(idValue)
    setUpdateValues((prev) => ({ ...prev, id: idString }))
    setDeleteValues((prev) => ({ ...prev, id: idString }))
    setHideSearchResults(true)
  }

  const renderSearchResults = () => {
    if (!searchResults || searchResults.length === 0) {
      return null
    }

    const getLabel = (item: EntitySearchItem) => {
      switch (entity) {
        case 'majors':
          return `${(item as Major).code} - ${(item as Major).name}`
        case 'users':
          return `${(item as User).name} ${(item as User).surname} - ${(item as User).email}`
        case 'rooms':
          return `${(item as Room).code} - ${(item as Room).location ?? ''}`
        default:
          return JSON.stringify(item)
      }
    }

    return (
      <div className='space-y-2'>
        <p className='text-sm font-semibold text-zinc-800'>Search results</p>
        <ul className='space-y-2'>
          {searchResults.map((item) => (
            <li
              key={String(item.id ?? getLabel(item))}
              className='flex items-center justify-between rounded-md border border-zinc-200 bg-white px-3 py-2 text-sm text-zinc-800'
            >
              <span className='pr-2'>{getLabel(item)}</span>
              <button
                type='button'
                className='rounded-md bg-indigo-600 px-3 py-1 text-xs font-semibold text-white hover:bg-indigo-500'
                onClick={() => handleSelectSearchResult(item)}
              >
                Select
              </button>
            </li>
          ))}
        </ul>
      </div>
    )
  }

  const createMutation = useMutation({
    mutationFn: async () => {
      setCreateError('')
      setCreateSuccess('')
      if (!baseUrl) {
        const msg = 'Missing backend URL'
        setCreateError(msg)
        throw new Error(msg)
      }
      const requiredError = validateRequiredFields(
        createFields[entity] ?? [],
        createValues,
      )
      if (requiredError) {
        setCreateError(requiredError)
        throw new Error(requiredError)
      }
      if (entity === 'users' && (createValues.password?.length ?? 0) < 8) {
        const msg = 'Password must be at least 8 characters'
        setCreateError(msg)
        throw new Error(msg)
      }
      const numberError = validateNumberFields(
        createFields[entity] ?? [],
        createValues,
      )
      if (numberError) {
        setCreateError(numberError)
        throw new Error(numberError)
      }

      const basePayload = toPayload(createFields[entity] ?? [], createValues, [
        'password',
      ])
      const payload =
        entity === 'users' && basePayload.active === undefined
          ? {
              user: { ...basePayload, active: true },
              password: createValues.password ?? '',
            }
          : basePayload
      if (Object.keys(payload).length === 0) {
        throw new Error('Empty payload')
      }

      const res = await fetch(`${baseUrl}/${entity}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      })

      if (!res.ok) {
        let message = `Failed to create ${entity}`
        try {
          const errorBody = await res.json()
          if (typeof errorBody?.message === 'string') {
            message = errorBody.message
          }
        } catch (e) {
          // ignore parse errors
        }
        throw new Error(message)
      }

      setCreateSuccess('Created successfully')
    },
    onError: (err: unknown) =>
      setCreateError((err as Error).message ?? 'Failed to create'),
  })

  const updateMutation = useMutation({
    mutationFn: async () => {
      const fields = updateFields[entity] ?? []
      const id = updateValues.id
      if (!baseUrl || !id) throw new Error('Missing backend URL or ID')
      setUpdateError('')
      setUpdateSuccess('')

      const numberError = validateNumberFields(fields, updateValues)
      if (numberError) {
        setUpdateError(numberError)
        throw new Error(numberError)
      }

      const payload = addMissingFieldsForUpdate(
        toPayload(fields, updateValues, ['id', 'password']),
      )

      payload.password = updateValues.password

      const res = await fetch(`${baseUrl}/${entity}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      })

      if (!res.ok) {
        throw new Error(`Failed to update ${entity} ${id}`)
      }

      setUpdateSuccess('Updated successfully')
    },
    onError: (err: unknown) =>
      setUpdateError((err as Error).message ?? 'Failed to update'),
  })

  const deleteMutation = useMutation({
    mutationFn: async () => {
      const id = deleteValues.id
      if (!baseUrl || !id) throw new Error('Missing backend URL or ID')
      setDeleteError('')
      setDeleteSuccess('')

      const numberError = validateNumberFields(
        deleteFields[entity] ?? [],
        deleteValues,
      )
      if (numberError) {
        setDeleteError(numberError)
        throw new Error(numberError)
      }

      const res = await fetch(`${baseUrl}/${entity}/${id}`, {
        method: 'DELETE',
      })

      if (!res.ok) {
        throw new Error(`Failed to delete ${entity} ${id}`)
      }

      setDeleteSuccess('Deleted successfully')
    },
    onError: (err: unknown) =>
      setDeleteError((err as Error).message ?? 'Failed to delete'),
  })

  const renderFields = (
    fields: FieldConfig[],
    values: Record<string, string>,
    onChange: (name: string, value: string) => void,
  ) =>
    fields.map((field) => {
      if (field.name === 'password') {
        return (
          <div
            key={field.name}
            className='relative flex items-center'
          >
            <input
              className='w-full rounded-md border border-zinc-200 pr-10 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100'
              placeholder={field.placeholder ?? field.label}
              type={showPassword ? 'text' : 'password'}
              value={values[field.name] ?? ''}
              onChange={(e) => onChange(field.name, e.target.value)}
            />
            <button
              type='button'
              aria-label={showPassword ? 'Hide password' : 'Show password'}
              className='absolute right-2 top-1/2 -translate-y-1/2 text-zinc-500 hover:text-indigo-600'
              onClick={() => setShowPassword((prev) => !prev)}
            >
              {showPassword ? (
                // crossed eye
                <svg xmlns='http://www.w3.org/2000/svg' className='h-5 w-5' fill='none' viewBox='0 0 24 24' stroke='currentColor' strokeWidth='1.5'>
                  <path strokeLinecap='round' strokeLinejoin='round' d='M3 3l18 18M9.88 9.88a3 3 0 104.24 4.24M6.1 6.1A9.74 9.74 0 003 12c1.5 2.7 4.7 6 9 6 1.7 0 3.2-.5 4.5-1.3m2.4-2.2c.6-.7 1.1-1.5 1.6-2.5-1.5-2.7-4.7-6-9-6-.9 0-1.7.1-2.5.3' />
                </svg>
              ) : (
                // eye
                <svg xmlns='http://www.w3.org/2000/svg' className='h-5 w-5' fill='none' viewBox='0 0 24 24' stroke='currentColor' strokeWidth='1.5'>
                  <path strokeLinecap='round' strokeLinejoin='round' d='M2.458 12C3.732 7.943 7.523 5 12 5c4.477 0 8.268 2.943 9.542 7-1.274 4.057-5.065 7-9.542 7-4.477 0-8.268-2.943-9.542-7z' />
                  <path strokeLinecap='round' strokeLinejoin='round' d='M15 12a3 3 0 11-6 0 3 3 0 016 0z' />
                </svg>
              )}
            </button>
          </div>
        )
      }

      if (field.options) {
        return (
          <select
            key={field.name}
            className='w-full rounded-md border border-zinc-200 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100'
            value={values[field.name] ?? ''}
            onChange={(e) => onChange(field.name, e.target.value)}
          >
            <option value=''>Select {field.label.toLowerCase()}</option>
            {field.options.map((opt) => (
              <option key={opt.value} value={opt.value}>
                {opt.label}
              </option>
            ))}
          </select>
        )
      }

      return (
        <input
          key={field.name}
          className='w-full rounded-md border border-zinc-200 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100'
          placeholder={field.placeholder ?? field.label}
          type={field.type ?? 'text'}
          value={values[field.name] ?? ''}
          onChange={(e) => onChange(field.name, e.target.value)}
        />
      )
    })

  return (
    <div className='space-y-4'>
      <div className='flex items-center gap-3'>
        <label
          className='text-sm font-semibold text-zinc-700'
          htmlFor='manage-entity-select'
        >
          Entity
        </label>
        <select
          id='manage-entity-select'
          className='rounded-md border border-zinc-200 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100'
          value={entity}
          onChange={(e) => handleEntityChange(e.target.value)}
        >
          {entities.map((item) => (
            <option key={item} value={item}>
              {item}
            </option>
          ))}
        </select>
      </div>

      <div className='rounded-xl border border-zinc-200 bg-white p-4 shadow-sm space-y-3'>
        <div className='flex flex-col gap-2 md:flex-row md:items-center md:gap-3'>
          <div className='flex-1 space-y-1'>
            <p className='text-sm font-semibold text-zinc-800'>
              Search entities
            </p>
            <p className='text-xs text-zinc-500'>
              Find an entity to prefill the ID for update/delete.
            </p>
          </div>
          <input
            className='w-full rounded-md border border-zinc-200 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-100 md:max-w-xs'
            placeholder='Search by name, email, code...'
            value={searchTerm}
            onChange={(e) => {
              setSearchTerm(e.target.value)
              setHideSearchResults(false)
            }}
          />
        </div>
        {isSearching && (
          <span className='text-xs text-zinc-500'>Searching...</span>
        )}
        {searchError && (
          <span className='text-xs text-red-600'>
            {(searchError as Error).message}
          </span>
        )}
        {hideSearchResults ? '' : renderSearchResults()}
      </div>

      <div className='grid gap-4 md:grid-cols-2'>
        <ActionCard
          title='Send POST'
          subtitle='Draft a new entity to create.'
          accent='primary'
          onAction={() => createMutation.mutate()}
          actionLabel='Send POST'
        >
          <div className='space-y-2'>
            {(() => {
              const msg = getErrorMessage(createMutation.error)
              return (
                (createError || msg) && (
                  <p className='text-xs text-red-600'>
                    {createError || msg || 'Error creating entity'}
                  </p>
                )
              )
            })()}
            {renderFields(
              createFields[entity] ?? [],
              createValues,
              (name, value) =>
                setCreateValues((prev) => ({ ...prev, [name]: value })),
            )}
            {createSuccess && (
              <p className='text-xs text-green-600'>{createSuccess}</p>
            )}
          </div>
        </ActionCard>

        <ActionCard
          title='Send PUT'
          subtitle='Target an existing entity and update it.'
          accent='warning'
          onAction={() => updateMutation.mutate()}
          actionLabel='Send PUT'
          disabled={
            !updateValues.id ||
            updateMutation.isPending ||
            (!!updateValues.id && !existingEntity)
          }
        >
          <div className='space-y-2'>
            {(() => {
              const msg = getErrorMessage(updateMutation.error)
              return (
                (updateError || msg) && (
                  <p className='text-xs text-red-600'>
                    {updateError || msg || 'Error updating entity'}
                  </p>
                )
              )
            })()}
            {renderFields(
              updateFields[entity] ?? [],
              updateValues,
              (name, value) =>
                setUpdateValues((prev) => ({ ...prev, [name]: value })),
            )}
            {updateSuccess && (
              <p className='text-xs text-green-600'>{updateSuccess}</p>
            )}
          </div>
        </ActionCard>

        <ActionCard
          title='Send DELETE'
          subtitle='Provide an identifier to remove an entity.'
          accent='danger'
          onAction={() => deleteMutation.mutate()}
          actionLabel='Send DELETE'
        >
          <div className='space-y-2'>
            {(() => {
              const msg = getErrorMessage(deleteMutation.error)
              return (
                (deleteError || msg) && (
                  <p className='text-xs text-red-600'>
                    {deleteError || msg || 'Error deleting entity'}
                  </p>
                )
              )
            })()}
            {renderFields(
              deleteFields[entity] ?? [],
              deleteValues,
              (name, value) =>
                setDeleteValues((prev) => ({ ...prev, [name]: value })),
            )}
            {deleteSuccess && (
              <p className='text-xs text-green-600'>{deleteSuccess}</p>
            )}
          </div>
        </ActionCard>
      </div>
    </div>
  )
}

export default ManageActions
