import { errorMessage } from '../api/errors'

export function Loading() {
  return <p className="muted">Wczytywanie…</p>
}

export function ErrorBox({ error }: { error: unknown }) {
  return (
    <p className="error-box" role="alert">
      {errorMessage(error)}
    </p>
  )
}
