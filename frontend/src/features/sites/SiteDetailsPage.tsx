import { Link, useNavigate, useParams } from 'react-router'
import { errorMessage } from '../../api/errors'
import { ConfirmButton } from '../../components/ConfirmButton'
import { ErrorBox, Loading } from '../../components/QueryState'
import { AssetsTable } from '../assets/AssetsTable'
import { useDeleteSite, useSite } from './api'
import { siteTypeLabels } from './labels'

export function SiteDetailsPage() {
  const { id = '' } = useParams()
  const navigate = useNavigate()
  const { data: site, isPending, isError, error } = useSite(id)
  const deleteSite = useDeleteSite()

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />

  return (
    <section>
      <p className="breadcrumbs">
        <Link to="/sites">Stacje</Link> / {site.code}
      </p>
      <div className="page-header">
        <h2>
          {site.code} <span className="muted">{site.name}</span>
        </h2>
        <div className="page-header__actions">
          <Link to={`/sites/${id}/edit`} className="button">
            Edytuj
          </Link>
          <ConfirmButton
            label="Usuń stację"
            pending={deleteSite.isPending}
            onConfirm={() => deleteSite.mutate(id, { onSuccess: () => navigate('/sites') })}
          />
        </div>
      </div>
      {deleteSite.isError && (
        <p className="error-box" role="alert">
          {errorMessage(deleteSite.error)}
        </p>
      )}

      <dl className="details">
        <div>
          <dt>Typ</dt>
          <dd>{siteTypeLabels[site.type]}</dd>
        </div>
        <div>
          <dt>Napięcie</dt>
          <dd>{site.voltageKv} kV</dd>
        </div>
        <div>
          <dt>Adres</dt>
          <dd>{site.address ?? '–'}</dd>
        </div>
      </dl>

      <div className="page-header">
        <h3>Urządzenia</h3>
        <Link to={`/assets/new?siteId=${id}`} className="button button--primary">
          Dodaj urządzenie
        </Link>
      </div>
      <AssetsTable siteId={id} />
    </section>
  )
}
