import { Link } from 'react-router'
import { errorMessage } from '../../api/errors'
import { ConfirmButton } from '../../components/ConfirmButton'
import { Pagination } from '../../components/Pagination'
import { ErrorBox, Loading } from '../../components/QueryState'
import { can } from '../auth/permissions'
import { useUser } from '../auth/useUser'
import { useAssets, useDeleteAsset, type AssetSearch } from './api'
import { assetStatusLabels, assetTypeLabels } from './labels'

interface AssetsTableProps {
  filter: Omit<AssetSearch, 'page'>
  page: number
  onPageChange: (page: number) => void
  showSite?: boolean
  emptyText: string
}

export function AssetsTable({ filter, page, onPageChange, showSite = true, emptyText }: AssetsTableProps) {
  const user = useUser()
  const { data, isPending, isError, error, isPlaceholderData } = useAssets({ ...filter, page })
  const deleteAsset = useDeleteAsset()

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />
  if (data.content.length === 0) return <p className="muted">{emptyText}</p>

  return (
    <>
      {deleteAsset.isError && (
        <p className="error-box" role="alert">
          {errorMessage(deleteAsset.error)}
        </p>
      )}
      <div className="table-wrap" style={{ opacity: isPlaceholderData ? 0.6 : 1 }}>
        <table className="table" aria-label="Urządzenia">
          <thead>
            <tr>
              <th>Nr seryjny</th>
              <th>Nazwa</th>
              {showSite && <th>Stacja</th>}
              <th>Typ</th>
              <th>Status</th>
              <th aria-label="Akcje" />
            </tr>
          </thead>
          <tbody>
            {data.content.map((asset) => (
              <tr key={asset.id}>
                <td>{asset.serialNumber}</td>
                <td>{asset.name}</td>
                {showSite && (
                  <td>
                    <Link to={`/sites/${asset.site.id}`}>{asset.site.code}</Link>
                  </td>
                )}
                <td>{assetTypeLabels[asset.type]}</td>
                <td>
                  <span className={`badge badge--${asset.status.toLowerCase()}`}>{assetStatusLabels[asset.status]}</span>
                </td>
                <td className="row-actions">
                  <Link
                    to={`/incidents/new?siteId=${asset.site.id}&assetId=${asset.id}`}
                    className="button button--small"
                  >
                    Zgłoś awarię
                  </Link>
                  {can.editMasterData(user) && (
                    <Link to={`/assets/${asset.id}/edit`} className="button button--small">
                      Edytuj
                    </Link>
                  )}
                  {can.deleteMasterData(user) && (
                    <ConfirmButton
                      label="Usuń"
                      pending={deleteAsset.isPending && deleteAsset.variables === asset.id}
                      onConfirm={() => deleteAsset.mutate(asset.id)}
                    />
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <Pagination page={data.page} totalPages={data.totalPages} onChange={onPageChange} />
    </>
  )
}
