import { Link, useParams } from 'react-router'
import { errorMessage } from '../../api/errors'
import { ErrorBox, Loading } from '../../components/QueryState'
import { formatDateTime } from '../../lib/format'
import { useChangeIncidentStatus, useIncident } from './api'
import { IncidentStatusBadge, SeverityBadge } from './badges'
import { transitionLabel } from './labels'

export function IncidentDetailsPage() {
  const { id = '' } = useParams()
  const { data: incident, isPending, isError, error } = useIncident(id)
  const changeStatus = useChangeIncidentStatus(id)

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
        {incident.status !== 'CLOSED' && (
          <Link to={`/incidents/${id}/edit`} className="button">
            Edytuj
          </Link>
        )}
      </div>

      {changeStatus.isError && (
        <p className="error-box" role="alert">
          {errorMessage(changeStatus.error)}
        </p>
      )}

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
          <dt>Rozwiązanie</dt>
          <dd>{incident.resolvedAt ? formatDateTime(incident.resolvedAt) : '–'}</dd>
        </div>
      </dl>

      {incident.description && <p className="description">{incident.description}</p>}

      {incident.allowedTransitions.length > 0 && (
        <div className="status-actions">
          <h3>Zmień status</h3>
          <div className="page-header__actions">
            {incident.allowedTransitions.map((next) => (
              <button
                key={next}
                type="button"
                className={next === 'CLOSED' ? 'button' : 'button button--primary'}
                disabled={changeStatus.isPending}
                onClick={() => changeStatus.mutate({ status: next, version: incident.version })}
              >
                {transitionLabel(incident.status, next)}
              </button>
            ))}
          </div>
        </div>
      )}
    </section>
  )
}
