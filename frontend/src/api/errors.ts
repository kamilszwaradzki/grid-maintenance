import type { FieldValues, Path, UseFormSetError } from 'react-hook-form'
import { ApiError } from './client'

export function errorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.problem?.detail) return error.problem.detail
    if (error.status >= 500) return 'Błąd serwera. Spróbuj ponownie później.'
    return `Żądanie odrzucone (HTTP ${error.status}).`
  }
  if (error instanceof TypeError) return 'Brak połączenia z serwerem.'
  return 'Wystąpił nieoczekiwany błąd.'
}

export function applyServerErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  fields: readonly Path<T>[],
): void {
  const violations = error instanceof ApiError ? (error.problem?.errors ?? []) : []
  const unmatched = violations.filter((violation) => {
    const field = fields.find((name) => name === violation.field)
    if (field) {
      setError(field, { type: 'server', message: violation.message })
    }
    return !field
  })

  if (violations.length === 0 || unmatched.length > 0) {
    setError('root.server', { type: 'server', message: errorMessage(error) })
  }
}
