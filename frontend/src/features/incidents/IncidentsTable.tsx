import { Link } from 'react-router'
import { Pagination } from '../../components/Pagination'
import { ErrorBox, Loading } from '../../components/QueryState'
import { formatDateTime } from '../../lib/format'
import { useIncidents, type IncidentSearch } from './api'
import { IncidentStatusBadge, SeverityBadge } from './badges'

interface IncidentsTableProps {
  filter: Omit<IncidentSearch, 'page'>
  page: number
  onPageChange: (page: number) => void
  showSite?: boolean
  emptyText: string
}

export function IncidentsTable({ filter, page, onPageChange, showSite = true, emptyText }: IncidentsTableProps) {
  const { data, isPending, isError, error, isPlaceholderData } = useIncidents({ ...filter, page })

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />
  if (data.content.length === 0) return <p className="muted">{emptyText}</p>

  return (
    <>
      <div className="table-wrap" style={{ opacity: isPlaceholderData ? 0.6 : 1 }}>
        <table className="table" aria-label="Zgłoszenia">
          <thead>
            <tr>
              <th>Wystąpienie</th>
              <th>Tytuł</th>
              <th>Urządzenie</th>
              {showSite && <th>Stacja</th>}
              <th>Ważność</th>
              <th>Status</th>
              <th>Przydzielone</th>
            </tr>
          </thead>
          <tbody>
            {data.content.map((incident) => (
              <tr key={incident.id}>
                <td className="nowrap">{formatDateTime(incident.occurredAt)}</td>
                <td>
                  <Link to={`/incidents/${incident.id}`}>{incident.title}</Link>
                </td>
                <td>
                  {incident.asset.serialNumber} <span className="muted">{incident.asset.name}</span>
                </td>
                {showSite && (
                  <td>
                    <Link to={`/sites/${incident.site.id}`}>{incident.site.code}</Link>
                  </td>
                )}
                <td>
                  <SeverityBadge severity={incident.severity} />
                </td>
                <td>
                  <IncidentStatusBadge status={incident.status} />
                </td>
                <td>{incident.assignee?.fullName ?? <span className="muted">–</span>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <Pagination page={data.page} totalPages={data.totalPages} onChange={onPageChange} />
    </>
  )
}
