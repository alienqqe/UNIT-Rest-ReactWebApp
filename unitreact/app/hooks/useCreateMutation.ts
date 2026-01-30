'use client'

import { useMutation } from '@tanstack/react-query'
import { FieldMap } from '../types/FieldMap'
import { EntityName } from '../types/EntityName'
import { toPayload } from '../utils/toPayload'
import {
  validateNumberFields,
  validateRequiredFields,
} from '../utils/validationFunctions'

export const useCreateMutation = (
  entity: EntityName,
  createFields: FieldMap,
  createValues: Record<string, string>,
  onSuccess?: () => void,
  onError?: (error: Error) => void,
) => {
  const baseUrl = process.env.NEXT_PUBLIC_BACKEND_URL ?? ''

  const createFunction = async () => {
    if (!baseUrl) {
      const msg = 'Missing backend URL'

      throw new Error(msg)
    }
    const requiredError = validateRequiredFields(
      createFields[entity] ?? [],
      createValues,
    )
    if (requiredError) {
      throw new Error(requiredError)
    }
    if (entity === 'users' && (createValues.password?.length ?? 0) < 8) {
      const msg = 'Password must be at least 8 characters'

      throw new Error(msg)
    }
    const numberError = validateNumberFields(
      createFields[entity] ?? [],
      createValues,
    )
    if (numberError) {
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

        if (typeof errorBody?.error === 'string') {
          message = `Error ${String(errorBody?.status)} - ${errorBody.error}`
        }
      } catch (e) {
        // ignore parse errors
      }
      throw new Error(message)
    }
  }

  return useMutation({
    mutationFn: createFunction,
    onSuccess: () => onSuccess?.(),
    onError: (err) => onError?.(err as Error),
  })
}
