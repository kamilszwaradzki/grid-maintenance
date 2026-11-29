import { Link } from 'react-router'
import { SearchInput } from '../../components/SearchInput'
import { useUrlFilters } from '../../hooks/useUrlFilters'
import { can } from '../auth/permissions'
import { useUser } from '../auth/useUser'
import { useSites } from '../sites/api'
import { AssetsTable } from './AssetsTable'
import { assetStatusLabels } from './labels'

const FILTERS = ['q', 'siteId', 'status'] as const

export function AssetListPage() {
  const user = useUser()
  const { filters, page, setFilter, setPage } = useUrlFilters(FILTERS)
  const sites = useSites({ page: 0, size: 100 })
  const filtered = Object.values(filters).some(Boolean)

  return (
    <section>
      <div className="page-header">
        <h2>Urządzenia</h2>
        {can.editMasterData(user) && (
          <Link to="/assets/new" className="button button--primary">
            Dodaj urządzenie
          </Link>
        )}
      </div>

      <div className="filters">
        <SearchInput
          value={filters.q}
          onSearch={(value) => setFilter('q', value)}
          label="Szukaj urządzeń"
          placeholder="Numer seryjny lub nazwa"
        />
        <select value={filters.siteId} onChange={(e) => setFilter('siteId', e.target.value)} aria-label="Stacja">
          <option value="">Wszystkie stacje</option>
          {sites.data?.content.map((site) => (
            <option key={site.id} value={site.id}>
              {site.code}
            </option>
          ))}
        </select>
        <select value={filters.status} onChange={(e) => setFilter('status', e.target.value)} aria-label="Status">
          <option value="">Każdy status</option>
          {Object.entries(assetStatusLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
      </div>

      <AssetsTable
        filter={filters}
        page={page}
        onPageChange={setPage}
        emptyText={filtered ? 'Brak urządzeń spełniających kryteria.' : 'Brak urządzeń.'}
      />
    </section>
  )
}
