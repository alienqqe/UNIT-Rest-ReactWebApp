import { FieldConfig } from '../types/FieldConfig'

// validate if value in input field is a valid number
export const validateNumberFields = (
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

// validate if fields have values in it
export const validateRequiredFields = (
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
