import { useForm } from 'react-hook-form'
import { applyServerErrors } from '../../api/errors'
import type { SiteInput, SiteType } from './api'
import { siteTypeLabels } from './labels'

export interface SiteFormValues {
  code: string
  name: string
  type: SiteType
  voltageKv: number
  address: string
}

const FIELDS = ['code', 'name', 'type', 'voltageKv', 'address'] as const

const EMPTY: SiteFormValues = { code: '', name: '', type: 'SUBSTATION', voltageKv: 15, address: '' }

interface SiteFormProps {
  initialValues?: SiteFormValues
  submitLabel: string
  onSubmit: (input: SiteInput) => Promise<unknown>
  onCancel: () => void
}

export function SiteForm({ initialValues = EMPTY, submitLabel, onSubmit, onCancel }: SiteFormProps) {
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<SiteFormValues>({ defaultValues: initialValues })

  const submit = handleSubmit(async (values) => {
    try {
      await onSubmit({ ...values, address: values.address.trim() || null })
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
        <span>Kod stacji</span>
        <input
          {...register('code', {
            required: 'Podaj kod stacji',
            maxLength: { value: 32, message: 'Maksymalnie 32 znaki' },
            pattern: { value: /^[A-Z0-9-]+$/, message: 'Tylko wielkie litery, cyfry i myślniki, np. GPZ-KRK-01' },
          })}
          aria-invalid={!!errors.code}
          placeholder="GPZ-KRK-01"
        />
        {errors.code && <small className="field__error">{errors.code.message}</small>}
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

      <label className="field">
        <span>Typ</span>
        <select {...register('type', { required: true })}>
          {Object.entries(siteTypeLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
      </label>

      <label className="field">
        <span>Napięcie znamionowe [kV]</span>
        <input
          type="number"
          {...register('voltageKv', {
            valueAsNumber: true,
            required: 'Podaj napięcie',
            min: { value: 1, message: 'Napięcie musi być dodatnie' },
            max: { value: 1000, message: 'Maksymalnie 1000 kV' },
            validate: (value) => Number.isInteger(value) || 'Podaj liczbę całkowitą',
          })}
          aria-invalid={!!errors.voltageKv}
        />
        {errors.voltageKv && <small className="field__error">{errors.voltageKv.message}</small>}
      </label>

      <label className="field">
        <span>Adres (opcjonalnie)</span>
        <input {...register('address', { maxLength: { value: 300, message: 'Maksymalnie 300 znaków' } })} />
        {errors.address && <small className="field__error">{errors.address.message}</small>}
      </label>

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
