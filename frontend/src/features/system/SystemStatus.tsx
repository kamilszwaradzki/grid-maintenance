import { useSystemInfo } from './useSystemInfo'

export function SystemStatus() {
  const { data, isPending, isError } = useSystemInfo()

  if (isPending) {
    return <span className="system-status">Łączenie z API…</span>
  }
  if (isError) {
    return (
      <span className="system-status system-status--error" role="alert">
        API niedostępne
      </span>
    )
  }
  return (
    <span className="system-status" data-testid="system-status">
      API <strong className="system-status__ok">online</strong> · v{data.version} · schemat V{data.schemaVersion}
    </span>
  )
}
