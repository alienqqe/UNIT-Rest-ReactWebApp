import { EntityByIdResult } from '../types/EntityByIdResult'
import { EntityName } from '../types/EntityName'

export const addMissingFieldsForUpdate = (
  payload: Record<string, unknown>,
  entity: EntityName,
  existingEntity: EntityByIdResult | undefined,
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
