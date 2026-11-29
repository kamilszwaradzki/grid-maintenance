import { useState } from 'react'
import { Link } from 'react-router'
import { errorMessage } from '../../api/errors'
import { ConfirmButton } from '../../components/ConfirmButton'
import { Pagination } from '../../components/Pagination'
import { ErrorBox, Loading } from '../../components/QueryState'
import { useDeleteAsset, useAssets } from './api'
import { assetStatusLabels, assetTypeLabels } from './labels'

export function AssetsTable({ siteId }: { siteId: string }) {
  const [page, setPage] = useState(0)
  const { data, isPending, isError, error } = useAssets({ siteId, page })
  const deleteAsset = useDeleteAsset()

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />
  if (data.content.length === 0) return <p className="muted">Ta stacja nie ma jeszcze urządzeń.</p>

  return (
    <>
      {deleteAsset.isError && (
        <p className="error-box" role="alert">
          {errorMessage(deleteAsset.error)}
        </p>
      )}
      <div className="table-wrap">
        <table className="table" aria-label="Urządzenia stacji">
          <thead>
            <tr>
              <th>Nr seryjny</th>
              <th>Nazwa</th>
              <th>Typ</th>
              <th>Status</th>
              <th>Producent</th>
              <th aria-label="Akcje" />
            </tr>
          </thead>
          <tbody>
            {data.content.map((asset) => (
              <tr key={asset.id}>
                <td>{asset.serialNumber}</td>
                <td>{asset.name}</td>
                <td>{assetTypeLabels[asset.type]}</td>
                <td>
                  <span className={`badge badge--${asset.status.toLowerCase()}`}>
                    {assetStatusLabels[asset.status]}
                  </span>
                </td>
                <td>{asset.manufacturer ?? '–'}</td>
                <td className="row-actions">
                  <Link to={`/assets/${asset.id}/edit`} className="button button--small">
                    Edytuj
                  </Link>
                  <ConfirmButton
                    label="Usuń"
                    pending={deleteAsset.isPending && deleteAsset.variables === asset.id}
                    onConfirm={() => deleteAsset.mutate(asset.id)}
                  />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
    </>
  )
}
