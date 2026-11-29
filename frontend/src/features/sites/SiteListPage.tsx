import { Link } from 'react-router'
import { Pagination } from '../../components/Pagination'
import { ErrorBox, Loading } from '../../components/QueryState'
import { SearchInput } from '../../components/SearchInput'
import { useUrlFilters } from '../../hooks/useUrlFilters'
import { can } from '../auth/permissions'
import { useUser } from '../auth/useUser'
import { useSites } from './api'
import { siteTypeLabels } from './labels'

export function SiteListPage() {
  const user = useUser()
  const { filters, page, setFilter, setPage } = useUrlFilters(['q'])
  const { q } = filters
  const { data, isPending, isError, error, isPlaceholderData } = useSites({ q, page })

  return (
    <section>
      <div className="page-header">
        <h2>Stacje</h2>
        {can.editMasterData(user) && (
          <Link to="/sites/new" className="button button--primary">
            Dodaj stację
          </Link>
        )}
      </div>

      <div className="filters">
        <SearchInput
          value={q}
          onSearch={(value) => setFilter('q', value)}
          label="Szukaj stacji"
          placeholder="Kod lub nazwa"
        />
      </div>

      {isPending && <Loading />}
      {isError && <ErrorBox error={error} />}
      {data && data.content.length === 0 && <p className="muted">Brak stacji{q && ` pasujących do „${q}”`}.</p>}
      {data && data.content.length > 0 && (
        <>
          <div className="table-wrap" style={{ opacity: isPlaceholderData ? 0.6 : 1 }}>
            <table className="table">
              <thead>
                <tr>
                  <th>Kod</th>
                  <th>Nazwa</th>
                  <th>Typ</th>
                  <th className="num">Napięcie</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((site) => (
                  <tr key={site.id}>
                    <td>
                      <Link to={`/sites/${site.id}`}>{site.code}</Link>
                    </td>
                    <td>{site.name}</td>
                    <td>{siteTypeLabels[site.type]}</td>
                    <td className="num">{site.voltageKv} kV</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
        </>
      )}
    </section>
  )
}
