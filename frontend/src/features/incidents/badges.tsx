import type { IncidentSeverity, IncidentStatus } from './api'
import { incidentStatusLabels, severityLabels } from './labels'

export function SeverityBadge({ severity }: { severity: IncidentSeverity }) {
  return <span className={`badge badge--severity-${severity.toLowerCase()}`}>{severityLabels[severity]}</span>
}

export function IncidentStatusBadge({ status }: { status: IncidentStatus }) {
  return <span className={`badge badge--incident-${status.toLowerCase()}`}>{incidentStatusLabels[status]}</span>
}
