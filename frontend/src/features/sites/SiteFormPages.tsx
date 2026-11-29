import { useNavigate, useParams } from 'react-router'
import { ErrorBox, Loading } from '../../components/QueryState'
import { useCreateSite, useSite, useUpdateSite } from './api'
import { SiteForm } from './SiteForm'

export function SiteCreatePage() {
  const navigate = useNavigate()
  const createSite = useCreateSite()

  return (
    <section>
      <h2>Nowa stacja</h2>
      <SiteForm
        submitLabel="Utwórz stację"
        onSubmit={async (input) => {
          const site = await createSite.mutateAsync(input)
          navigate(`/sites/${site.id}`)
        }}
        onCancel={() => navigate('/sites')}
      />
    </section>
  )
}

export function SiteEditPage() {
  const { id = '' } = useParams()
  const navigate = useNavigate()
  const { data: site, isPending, isError, error } = useSite(id)
  const updateSite = useUpdateSite(id)

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />

  return (
    <section>
      <h2>Edycja stacji {site.code}</h2>
      <SiteForm
        initialValues={{ ...site, address: site.address ?? '' }}
        submitLabel="Zapisz zmiany"
        onSubmit={async (input) => {
          await updateSite.mutateAsync({ ...input, version: site.version })
          navigate(`/sites/${id}`)
        }}
        onCancel={() => navigate(`/sites/${id}`)}
      />
    </section>
  )
}
