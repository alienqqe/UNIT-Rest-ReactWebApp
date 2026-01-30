export const getErrorMessage = (err: unknown) => {
  if (!err) return null
  if (err instanceof Error) return err.message
  if (typeof err === 'string') return err
  return 'Unexpected error'
}
