import { Link } from 'react-router'
import { useUrlFilters } from '../../hooks/useUrlFilters'
import { useUser } from '../auth/useUser'
import { useSites } from '../sites/api'
import { incidentStatusLabels, severityLabels } from './labels'
import { IncidentsTable } from './IncidentsTable'

const FILTERS = ['siteId', 'status', 'severity', 'assigneeId'] as const

export function IncidentListPage() {
  const user = useUser()
  const { filters, page, setFilter, setPage } = useUrlFilters(FILTERS)
  const sites = useSites({ page: 0, size: 100 })
  const filtered = Object.values(filters).some(Boolean)

  return (
    <section>
      <div className="page-header">
        <h2>Zgłoszenia awarii</h2>
        <Link to="/incidents/new" className="button button--primary">
          Zgłoś awarię
        </Link>
      </div>

      <div className="filters">
        <select value={filters.siteId} onChange={(e) => setFilter('siteId', e.target.value)} aria-label="Stacja">
          <option value="">Wszystkie stacje</option>
          {sites.data?.content.map((site) => (
            <option key={site.id} value={site.id}>
              {site.code}
            </option>
          ))}
        </select>
        <select value={filters.status} onChange={(e) => setFilter('status', e.target.value)} aria-label="Status">
          <option value="">Wszystkie statusy</option>
          {Object.entries(incidentStatusLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        <select value={filters.severity} onChange={(e) => setFilter('severity', e.target.value)} aria-label="Ważność">
          <option value="">Każda ważność</option>
          {Object.entries(severityLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        <label className="checkbox">
          <input
            type="checkbox"
            checked={filters.assigneeId === user.id}
            onChange={(e) => setFilter('assigneeId', e.target.checked ? user.id : '')}
          />
          Przydzielone do mnie
        </label>
      </div>

      <IncidentsTable
        filter={filters}
        page={page}
        onPageChange={setPage}
        emptyText={filtered ? 'Brak zgłoszeń spełniających kryteria.' : 'Brak zgłoszeń.'}
      />
    </section>
  )
}
