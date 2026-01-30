import { useMutation } from '@tanstack/react-query'
import { EntityByIdResult } from '../types/EntityByIdResult'
import { FieldMap } from '../types/FieldMap'
import { addMissingFieldsForUpdate } from '../utils/addMissingFieldsForUpdate'
import { toPayload } from '../utils/toPayload'
import { validateNumberFields } from '../utils/validationFunctions'
import { EntityName } from '../types/EntityName'

export const useUpdateMutation = (
  entity: EntityName,
  updateFields: FieldMap,
  updateValues: Record<string, string>,
  existingEntity: EntityByIdResult | undefined,
  onSuccess?: () => void,
  onError?: (error: Error) => void,
) => {
  const baseUrl = process.env.NEXT_PUBLIC_BACKEND_URL ?? ''

  const extractErrorMessage = async (res: Response, fallback: string) => {
    try {
      const contentType = res.headers.get('content-type') ?? ''
      if (contentType.includes('application/json')) {
        const body = await res.clone().json()
        if (typeof body?.message === 'string') return body.message
        if (typeof body?.error === 'string') return body.error
        if (typeof body === 'string') return body
        return JSON.stringify(body)
      }
      const text = await res.clone().text()
      if (text) return text
    } catch {
      // ignore parsing issues
    }
    return fallback
  }

  const updateFunction = async () => {
    const fields = updateFields[entity] ?? []
    const id = updateValues.id
    if (!baseUrl || !id) throw new Error('Missing backend URL or ID')

    const numberError = validateNumberFields(fields, updateValues)
    if (numberError) {
      throw new Error(numberError)
    }

    const payload = addMissingFieldsForUpdate(
      toPayload(fields, updateValues, ['id', 'password']),
      entity,
      existingEntity,
    )

    payload.password = updateValues.password

    const res = await fetch(`${baseUrl}/${entity}/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })

    if (!res.ok) {
      const fallback = `Failed to update ${entity} id: ${id} (status ${res.status})`
      const message = await extractErrorMessage(res, fallback)
      throw new Error(message)
    }
  }

  return useMutation({
    mutationFn: updateFunction,
    onSuccess: () => onSuccess?.(),
    onError: (err) => onError?.(err as Error),
  })
}
