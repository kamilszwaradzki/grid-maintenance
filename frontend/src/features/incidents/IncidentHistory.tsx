import { ErrorBox, Loading } from '../../components/QueryState'
import { formatDateTime } from '../../lib/format'
import { useIncidentHistory } from './api'
import { IncidentStatusBadge } from './badges'
import { historyLabels } from './labels'

export function IncidentHistory({ incidentId }: { incidentId: string }) {
  const { data, isPending, isError, error } = useIncidentHistory(incidentId)

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />

  return (
    <ol className="timeline" aria-label="Historia zmian">
      {data.map((entry) => (
        <li key={entry.id}>
          <div className="timeline__meta">
            <time dateTime={entry.occurredAt}>{formatDateTime(entry.occurredAt)}</time>
            {entry.fromStatus !== entry.toStatus && <IncidentStatusBadge status={entry.toStatus} />}
          </div>
          <p>
            <strong>{entry.actor?.fullName ?? 'System'}</strong> {historyLabels[entry.action]}
            {entry.action === 'ASSIGNED' && entry.assignee && <> → {entry.assignee.fullName}</>}
          </p>
          {entry.comment && <blockquote>{entry.comment}</blockquote>}
        </li>
      ))}
    </ol>
  )
}
