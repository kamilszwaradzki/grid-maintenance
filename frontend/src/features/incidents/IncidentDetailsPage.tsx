import { Link, useParams } from 'react-router'
import { ErrorBox, Loading } from '../../components/QueryState'
import { formatDateTime } from '../../lib/format'
import { useIncident } from './api'
import { AssignPanel } from './AssignPanel'
import { IncidentStatusBadge, SeverityBadge } from './badges'
import { IncidentActions } from './IncidentActions'
import { IncidentHistory } from './IncidentHistory'

export function IncidentDetailsPage() {
  const { id = '' } = useParams()
  const { data: incident, isPending, isError, error } = useIncident(id)

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />

  return (
    <section>
      <p className="breadcrumbs">
        <Link to="/incidents">Zgłoszenia</Link> / {incident.title}
      </p>
      <div className="page-header">
        <h2>
          {incident.title} <IncidentStatusBadge status={incident.status} />
        </h2>
        {incident.canEdit && (
          <Link to={`/incidents/${id}/edit`} className="button">
            Edytuj
          </Link>
        )}
      </div>

      <dl className="details">
        <div>
          <dt>Ważność</dt>
          <dd>
            <SeverityBadge severity={incident.severity} />
          </dd>
        </div>
        <div>
          <dt>Stacja</dt>
          <dd>
            <Link to={`/sites/${incident.site.id}`}>{incident.site.code}</Link>
          </dd>
        </div>
        <div>
          <dt>Urządzenie</dt>
          <dd>
            {incident.asset.serialNumber} <span className="muted">{incident.asset.name}</span>
          </dd>
        </div>
        <div>
          <dt>Wystąpienie</dt>
          <dd>{formatDateTime(incident.occurredAt)}</dd>
        </div>
        <div>
          <dt>Zgłaszający</dt>
          <dd>{incident.reportedBy?.fullName ?? '–'}</dd>
        </div>
        <div>
          <dt>Przydzielone</dt>
          <dd>{incident.assignee?.fullName ?? 'nikt'}</dd>
        </div>
        <div>
          <dt>Rozwiązanie</dt>
          <dd>{incident.resolvedAt ? formatDateTime(incident.resolvedAt) : '–'}</dd>
        </div>
      </dl>

      {incident.description && <p className="description">{incident.description}</p>}

      <div className="panels">
        <IncidentActions key={`${incident.id}-${incident.version}`} incident={incident} />
        <AssignPanel key={`assign-${incident.version}`} incident={incident} />
      </div>

      <div className="page-header">
        <h3>Historia zmian</h3>
      </div>
      <IncidentHistory incidentId={incident.id} />
    </section>
  )
}
