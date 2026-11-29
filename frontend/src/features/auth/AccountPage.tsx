import { useForm } from 'react-hook-form'
import { applyServerErrors } from '../../api/errors'
import { useChangePassword } from './api'
import { roleLabels } from './permissions'
import { useUser } from './useUser'

interface PasswordValues {
  currentPassword: string
  newPassword: string
  confirmation: string
}

const FIELDS = ['currentPassword', 'newPassword'] as const

export function AccountPage() {
  const user = useUser()
  const changePassword = useChangePassword()
  const {
    register,
    handleSubmit,
    setError,
    reset,
    getValues,
    formState: { errors, isSubmitting, isSubmitSuccessful },
  } = useForm<PasswordValues>({ defaultValues: { currentPassword: '', newPassword: '', confirmation: '' } })

  const submit = handleSubmit(async ({ currentPassword, newPassword }) => {
    try {
      await changePassword.mutateAsync({ currentPassword, newPassword })
      reset()
    } catch (error) {
      applyServerErrors(error, setError, FIELDS)
      throw error
    }
  })

  return (
    <section>
      <h2>Moje konto</h2>
      <dl className="details">
        <div>
          <dt>Imię i nazwisko</dt>
          <dd>{user.fullName}</dd>
        </div>
        <div>
          <dt>E-mail</dt>
          <dd>{user.email}</dd>
        </div>
        <div>
          <dt>Rola</dt>
          <dd>{roleLabels[user.role]}</dd>
        </div>
      </dl>

      <div className="page-header">
        <h3>Zmiana hasła</h3>
      </div>
      <form className="form" onSubmit={(event) => submit(event).catch(() => {})} noValidate>
        {errors.root?.server && (
          <p className="error-box" role="alert">
            {errors.root.server.message}
          </p>
        )}
        {isSubmitSuccessful && <p className="success-box">Hasło zostało zmienione.</p>}
        <label className="field">
          <span>Obecne hasło</span>
          <input
            type="password"
            autoComplete="current-password"
            {...register('currentPassword', { required: 'Podaj obecne hasło' })}
          />
          {errors.currentPassword && <small className="field__error">{errors.currentPassword.message}</small>}
        </label>
        <label className="field">
          <span>Nowe hasło</span>
          <input
            type="password"
            autoComplete="new-password"
            {...register('newPassword', {
              required: 'Podaj nowe hasło',
              minLength: { value: 12, message: 'Co najmniej 12 znaków' },
              maxLength: { value: 72, message: 'Maksymalnie 72 znaki' },
            })}
          />
          {errors.newPassword && <small className="field__error">{errors.newPassword.message}</small>}
        </label>
        <label className="field">
          <span>Powtórz nowe hasło</span>
          <input
            type="password"
            autoComplete="new-password"
            {...register('confirmation', {
              validate: (value) => value === getValues('newPassword') || 'Hasła się różnią',
            })}
          />
          {errors.confirmation && <small className="field__error">{errors.confirmation.message}</small>}
        </label>
        <div className="form__actions">
          <button type="submit" className="button button--primary" disabled={isSubmitting}>
            Zmień hasło
          </button>
        </div>
      </form>
    </section>
  )
}
