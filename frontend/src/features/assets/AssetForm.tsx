import { useForm } from 'react-hook-form'
import { applyServerErrors } from '../../api/errors'
import { ErrorBox, Loading } from '../../components/QueryState'
import { useSites, type Site } from '../sites/api'
import type { AssetInput, AssetStatus, AssetType } from './api'
import { assetStatusLabels, assetTypeLabels } from './labels'

export interface AssetFormValues {
  siteId: string
  serialNumber: string
  name: string
  type: AssetType
  status: AssetStatus
  manufacturer: string
  installedOn: string
}

const FIELDS = ['siteId', 'serialNumber', 'name', 'type', 'status', 'manufacturer', 'installedOn'] as const

interface AssetFormProps {
  initialValues: AssetFormValues
  submitLabel: string
  onSubmit: (input: AssetInput) => Promise<unknown>
  onCancel: () => void
}

const today = () => new Date().toISOString().slice(0, 10)

export function AssetForm(props: AssetFormProps) {
  const sites = useSites({ page: 0, size: 100 })

  // A <select> rendered before its options exist drops the preselected value, so wait for the sites.
  if (sites.isPending) return <Loading />
  if (sites.isError) return <ErrorBox error={sites.error} />
  return <AssetFormFields {...props} sites={sites.data.content} />
}

function AssetFormFields({
  initialValues,
  submitLabel,
  onSubmit,
  onCancel,
  sites,
}: AssetFormProps & { sites: Site[] }) {
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<AssetFormValues>({ defaultValues: initialValues })

  const submit = handleSubmit(async (values) => {
    try {
      await onSubmit({
        ...values,
        manufacturer: values.manufacturer.trim() || null,
        installedOn: values.installedOn || null,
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

      <label className="field">
        <span>Stacja</span>
        <select {...register('siteId', { required: 'Wybierz stację' })} aria-invalid={!!errors.siteId}>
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
        <span>Numer seryjny</span>
        <input
          {...register('serialNumber', {
            required: 'Podaj numer seryjny',
            maxLength: { value: 64, message: 'Maksymalnie 64 znaki' },
          })}
          aria-invalid={!!errors.serialNumber}
        />
        {errors.serialNumber && <small className="field__error">{errors.serialNumber.message}</small>}
      </label>

      <label className="field">
        <span>Nazwa</span>
        <input
          {...register('name', {
            required: 'Podaj nazwę',
            maxLength: { value: 200, message: 'Maksymalnie 200 znaków' },
          })}
          aria-invalid={!!errors.name}
        />
        {errors.name && <small className="field__error">{errors.name.message}</small>}
      </label>

      <div className="form__row">
        <label className="field">
          <span>Typ</span>
          <select {...register('type', { required: true })}>
            {Object.entries(assetTypeLabels).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </label>

        <label className="field">
          <span>Status</span>
          <select {...register('status', { required: true })}>
            {Object.entries(assetStatusLabels).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </label>
      </div>

      <div className="form__row">
        <label className="field">
          <span>Producent (opcjonalnie)</span>
          <input {...register('manufacturer', { maxLength: { value: 100, message: 'Maksymalnie 100 znaków' } })} />
          {errors.manufacturer && <small className="field__error">{errors.manufacturer.message}</small>}
        </label>

        <label className="field">
          <span>Data instalacji (opcjonalnie)</span>
          <input
            type="date"
            max={today()}
            {...register('installedOn', {
              validate: (value) => !value || value <= today() || 'Data nie może być z przyszłości',
            })}
            aria-invalid={!!errors.installedOn}
          />
          {errors.installedOn && <small className="field__error">{errors.installedOn.message}</small>}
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
