import { type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router'
import { Pagination } from '../../components/Pagination'
import { ErrorBox, Loading } from '../../components/QueryState'
import { useSites } from './api'
import { siteTypeLabels } from './labels'

export function SiteListPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const q = searchParams.get('q') ?? ''
  const page = Number(searchParams.get('page') ?? 0)
  const { data, isPending, isError, error, isPlaceholderData } = useSites({ q, page })

  const onSearch = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const value = new FormData(event.currentTarget).get('q')?.toString().trim() ?? ''
    setSearchParams(value ? { q: value } : {})
  }

  const goToPage = (next: number) => {
    setSearchParams({ ...(q && { q }), page: String(next) })
  }

  return (
    <section>
      <div className="page-header">
        <h2>Stacje</h2>
        <Link to="/sites/new" className="button button--primary">
          Dodaj stację
        </Link>
      </div>

      <form className="search" onSubmit={onSearch} role="search">
        <input name="q" defaultValue={q} placeholder="Szukaj po kodzie lub nazwie" aria-label="Szukaj stacji" />
        <button type="submit" className="button">
          Szukaj
        </button>
      </form>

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
          <Pagination page={data.page} totalPages={data.totalPages} onChange={goToPage} />
        </>
      )}
    </section>
  )
}
