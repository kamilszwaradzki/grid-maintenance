import { useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { applyServerErrors } from '../../api/errors'
import { ErrorBox, Loading } from '../../components/QueryState'
import { fromDateTimeLocal, toDateTimeLocal } from '../../lib/format'
import { useAssets } from '../assets/api'
import { useSites, type Site } from '../sites/api'
import type { Incident, IncidentInput, IncidentSeverity } from './api'
import { severityLabels } from './labels'

export interface IncidentFormValues {
  siteId: string
  assetId: string
  title: string
  description: string
  severity: IncidentSeverity
  occurredAt: string
}

const FIELDS = ['assetId', 'title', 'description', 'severity', 'occurredAt'] as const

interface IncidentFormProps {
  initialValues: IncidentFormValues
  lockedAsset?: Pick<Incident, 'asset' | 'site'>
  submitLabel: string
  onSubmit: (input: IncidentInput) => Promise<unknown>
  onCancel: () => void
}

export function IncidentForm(props: IncidentFormProps) {
  const sites = useSites({ page: 0, size: 100 })
  // A <select> rendered before its options exist drops the preselected value, so wait for both lists.
  const waitForAssets = !props.lockedAsset && props.initialValues.siteId !== ''
  const preselectedAssets = useAssets({ siteId: props.initialValues.siteId, size: 100 }, { enabled: waitForAssets })
  if (sites.isPending || (waitForAssets && preselectedAssets.isPending)) return <Loading />
  if (sites.isError) return <ErrorBox error={sites.error} />
  return <IncidentFormFields {...props} sites={sites.data.content} />
}

function IncidentFormFields({
  initialValues,
  lockedAsset,
  submitLabel,
  onSubmit,
  onCancel,
  sites,
}: IncidentFormProps & { sites: Site[] }) {
  const {
    register,
    handleSubmit,
    setError,
    setValue,
    control,
    formState: { errors, isSubmitting },
  } = useForm<IncidentFormValues>({ defaultValues: initialValues })

  const siteId = useWatch({ control, name: 'siteId' })
  const assets = useAssets({ siteId, size: 100 }, { enabled: !lockedAsset && siteId !== '' })
  const [now] = useState(() => toDateTimeLocal(new Date()))

  const submit = handleSubmit(async (values) => {
    try {
      await onSubmit({
        assetId: values.assetId,
        title: values.title,
        description: values.description.trim() || null,
        severity: values.severity,
        occurredAt: fromDateTimeLocal(values.occurredAt),
      })
    } catch (error) {
      applyServerErrors(error, setError, FIELDS)
    }
  })

  return (
    <form className="form" onSubmit={submit} noValidate>
      {errors.root?.server && (
        <p className="error-box" role="alert">
          {errors.root.server.message}
        </p>
      )}

      {lockedAsset ? (
        <p className="locked-field">
          Urządzenie: <strong>{lockedAsset.asset.serialNumber}</strong> {lockedAsset.asset.name} ·{' '}
          {lockedAsset.site.code}
        </p>
      ) : (
        <div className="form__row">
          <label className="field">
            <span>Stacja</span>
            <select
              {...register('siteId', {
                required: 'Wybierz stację',
                onChange: () => setValue('assetId', ''),
              })}
              aria-invalid={!!errors.siteId}
            >
              <option value="">– wybierz –</option>
              {sites.map((site) => (
                <option key={site.id} value={site.id}>
                  {site.code} – {site.name}
                </option>
              ))}
            </select>
            {errors.siteId && <small className="field__error">{errors.siteId.message}</small>}
          </label>

          <label className="field">
            <span>Urządzenie</span>
            <select
              {...register('assetId', { required: 'Wybierz urządzenie' })}
              disabled={!siteId || assets.isLoading}
              aria-invalid={!!errors.assetId}
            >
              <option value="">{siteId ? '– wybierz –' : 'najpierw wybierz stację'}</option>
              {assets.data?.content.map((asset) => (
                <option key={asset.id} value={asset.id}>
                  {asset.serialNumber} – {asset.name}
                </option>
              ))}
            </select>
            {errors.assetId && <small className="field__error">{errors.assetId.message}</small>}
          </label>
        </div>
      )}

      <label className="field">
        <span>Tytuł</span>
        <input
          {...register('title', {
            required: 'Opisz krótko awarię',
            maxLength: { value: 200, message: 'Maksymalnie 200 znaków' },
          })}
          aria-invalid={!!errors.title}
          placeholder="np. Zadziałanie zabezpieczenia nadprądowego"
        />
        {errors.title && <small className="field__error">{errors.title.message}</small>}
      </label>

      <label className="field">
        <span>Opis (opcjonalnie)</span>
        <textarea
          rows={4}
          {...register('description', { maxLength: { value: 4000, message: 'Maksymalnie 4000 znaków' } })}
        />
        {errors.description && <small className="field__error">{errors.description.message}</small>}
      </label>

      <div className="form__row">
        <label className="field">
          <span>Ważność</span>
          <select {...register('severity', { required: true })}>
            {Object.entries(severityLabels).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </label>

        <label className="field">
          <span>Czas wystąpienia</span>
          <input
            type="datetime-local"
            max={now}
            {...register('occurredAt', {
              required: 'Podaj czas wystąpienia',
              validate: (value) => new Date(value) <= new Date() || 'Czas nie może być z przyszłości',
            })}
            aria-invalid={!!errors.occurredAt}
          />
          {errors.occurredAt && <small className="field__error">{errors.occurredAt.message}</small>}
        </label>
      </div>

      <div className="form__actions">
        <button type="submit" className="button button--primary" disabled={isSubmitting}>
          {isSubmitting ? 'Zapisywanie…' : submitLabel}
        </button>
        <button type="button" className="button" onClick={onCancel}>
          Anuluj
        </button>
      </div>
    </form>
  )
}
