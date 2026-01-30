import { useMutation } from '@tanstack/react-query'
import { FieldMap } from '../types/FieldMap'
import { EntityName } from '../types/EntityName'
import { validateNumberFields } from '../utils/validationFunctions'

export const useDeleteMutation = (
  entity: EntityName,
  deleteFields: FieldMap,
  deleteValues: Record<string, string>,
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

  const deleteFunction = async () => {
    const id = deleteValues.id
    if (!baseUrl || !id) throw new Error('Missing backend URL or ID')

    const numberError = validateNumberFields(
      deleteFields[entity] ?? [],
      deleteValues,
    )
    if (numberError) {
      throw new Error(numberError)
    }

    const res = await fetch(`${baseUrl}/${entity}/${id}`, {
      method: 'DELETE',
    })

    if (!res.ok) {
      const fallback = `Failed to delete ${entity} id: ${id} (status ${res.status})`
      const message = await extractErrorMessage(res, fallback)
      throw new Error(message)
    }
  }

  return useMutation({
    mutationFn: deleteFunction,
    onSuccess: () => onSuccess?.(),
    onError: (err: Error) => onError?.(err as Error),
  })
}
