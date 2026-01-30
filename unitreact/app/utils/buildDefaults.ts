import { FieldConfig } from '../types/FieldConfig'

export const buildDefaults = (fields: FieldConfig[]) => {
  const defaults: Record<string, string> = {}
  for (const field of fields) {
    defaults[field.name] = ''
  }
  return defaults
}
