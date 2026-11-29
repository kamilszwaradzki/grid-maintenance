import { useNavigate, useParams, useSearchParams } from 'react-router'
import { ErrorBox, Loading } from '../../components/QueryState'
import { useCreateAsset, useAsset, useUpdateAsset } from './api'
import { AssetForm } from './AssetForm'

export function AssetCreatePage() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const siteId = searchParams.get('siteId') ?? ''
  const createAsset = useCreateAsset()
  const back = () => navigate(siteId ? `/sites/${siteId}` : '/assets')

  return (
    <section>
      <h2>Nowe urządzenie</h2>
      <AssetForm
        initialValues={{
          siteId,
          serialNumber: '',
          name: '',
          type: 'TRANSFORMER',
          status: 'IN_SERVICE',
          manufacturer: '',
          installedOn: '',
        }}
        submitLabel="Dodaj urządzenie"
        onSubmit={async (input) => {
          const asset = await createAsset.mutateAsync(input)
          navigate(`/sites/${asset.site.id}`)
        }}
        onCancel={back}
      />
    </section>
  )
}

export function AssetEditPage() {
  const { id = '' } = useParams()
  const navigate = useNavigate()
  const { data: asset, isPending, isError, error } = useAsset(id)
  const updateAsset = useUpdateAsset(id)

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />

  return (
    <section>
      <h2>Edycja urządzenia {asset.serialNumber}</h2>
      <AssetForm
        initialValues={{
          siteId: asset.site.id,
          serialNumber: asset.serialNumber,
          name: asset.name,
          type: asset.type,
          status: asset.status,
          manufacturer: asset.manufacturer ?? '',
          installedOn: asset.installedOn ?? '',
        }}
        submitLabel="Zapisz zmiany"
        onSubmit={async (input) => {
          const saved = await updateAsset.mutateAsync({ ...input, version: asset.version })
          navigate(`/sites/${saved.site.id}`)
        }}
        onCancel={() => navigate(`/sites/${asset.site.id}`)}
      />
    </section>
  )
}
