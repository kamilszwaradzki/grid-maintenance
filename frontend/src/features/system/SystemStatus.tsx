import { useSystemInfo } from './useSystemInfo'

export function SystemStatus() {
  const { data, isPending, isError, error } = useSystemInfo()

  if (isPending) {
    return <p className="status status--pending">Łączenie z backendem…</p>
  }

  if (isError) {
    return (
      <p className="status status--error" role="alert">
        Backend niedostępny: {error.message}
      </p>
    )
  }

  return (
    <dl className="status status--ok" data-testid="system-status">
      <div>
        <dt>API</dt>
        <dd>online</dd>
      </div>
      <div>
        <dt>Wersja</dt>
        <dd>{data.version}</dd>
      </div>
      <div>
        <dt>Schemat bazy</dt>
        <dd>V{data.schemaVersion}</dd>
      </div>
    </dl>
  )
}
