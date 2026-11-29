import { useState } from 'react'
import { useNavigate, useParams, useSearchParams } from 'react-router'
import { ErrorBox, Loading } from '../../components/QueryState'
import { toDateTimeLocal } from '../../lib/format'
import { useCreateIncident, useIncident, useUpdateIncident } from './api'
import { IncidentForm } from './IncidentForm'

export function IncidentCreatePage() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const createIncident = useCreateIncident()
  const [initialValues] = useState(() => ({
    siteId: searchParams.get('siteId') ?? '',
    assetId: searchParams.get('assetId') ?? '',
    title: '',
    description: '',
    severity: 'MEDIUM' as const,
    occurredAt: toDateTimeLocal(new Date()),
  }))

  return (
    <section>
      <h2>Zgłoszenie awarii</h2>
      <IncidentForm
        initialValues={initialValues}
        submitLabel="Zgłoś"
        onSubmit={async (input) => {
          const incident = await createIncident.mutateAsync(input)
          navigate(`/incidents/${incident.id}`)
        }}
        onCancel={() => navigate(-1)}
      />
    </section>
  )
}

export function IncidentEditPage() {
  const { id = '' } = useParams()
  const navigate = useNavigate()
  const { data: incident, isPending, isError, error } = useIncident(id)
  const updateIncident = useUpdateIncident(id)

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />

  return (
    <section>
      <h2>Edycja zgłoszenia</h2>
      <IncidentForm
        lockedAsset={incident}
        initialValues={{
          siteId: incident.site.id,
          assetId: incident.asset.id,
          title: incident.title,
          description: incident.description ?? '',
          severity: incident.severity,
          occurredAt: toDateTimeLocal(new Date(incident.occurredAt)),
        }}
        submitLabel="Zapisz zmiany"
        onSubmit={async (input) => {
          await updateIncident.mutateAsync({ ...input, version: incident.version })
          navigate(`/incidents/${id}`)
        }}
        onCancel={() => navigate(`/incidents/${id}`)}
      />
    </section>
  )
}
