import { FieldConfig } from '../types/FieldConfig'

// convert data from inputs to record
export const toPayload = (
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
