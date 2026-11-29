import { useForm } from 'react-hook-form'
import { applyServerErrors, errorMessage } from '../../api/errors'
import { ErrorBox, Loading } from '../../components/QueryState'
import type { Role } from '../auth/api'
import { roleLabels } from '../auth/permissions'
import { useUser } from '../auth/useUser'
import { useCreateUser, useUpdateUser, useUsers } from './api'

interface NewUserValues {
  email: string
  fullName: string
  role: Role
  password: string
}

const FIELDS = ['email', 'fullName', 'role', 'password'] as const

export function UsersPage() {
  const me = useUser()
  const users = useUsers()
  const updateUser = useUpdateUser()

  return (
    <section>
      <div className="page-header">
        <h2>Użytkownicy</h2>
      </div>
      {updateUser.isError && (
        <p className="error-box" role="alert">
          {errorMessage(updateUser.error)}
        </p>
      )}
      {users.isPending && <Loading />}
      {users.isError && <ErrorBox error={users.error} />}
      {users.data && (
        <div className="table-wrap">
          <table className="table" aria-label="Użytkownicy">
            <thead>
              <tr>
                <th>Imię i nazwisko</th>
                <th>E-mail</th>
                <th>Rola</th>
                <th>Konto</th>
              </tr>
            </thead>
            <tbody>
              {users.data.map((user) => {
                const isMe = user.id === me.id
                return (
                  <tr key={user.id}>
                    <td>{user.fullName}</td>
                    <td>{user.email}</td>
                    <td>
                      <select
                        value={user.role}
                        disabled={isMe || updateUser.isPending}
                        aria-label={`Rola: ${user.fullName}`}
                        onChange={(e) => updateUser.mutate({ ...user, role: e.target.value as Role })}
                      >
                        {Object.entries(roleLabels).map(([value, label]) => (
                          <option key={value} value={value}>
                            {label}
                          </option>
                        ))}
                      </select>
                    </td>
                    <td>
                      <button
                        type="button"
                        className={user.enabled ? 'button button--small' : 'button button--small button--danger'}
                        disabled={isMe || updateUser.isPending}
                        onClick={() => updateUser.mutate({ ...user, enabled: !user.enabled })}
                      >
                        {user.enabled ? 'Aktywne – zablokuj' : 'Zablokowane – odblokuj'}
                      </button>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      <div className="page-header">
        <h3>Nowy użytkownik</h3>
      </div>
      <NewUserForm />
    </section>
  )
}

function NewUserForm() {
  const createUser = useCreateUser()
  const {
    register,
    handleSubmit,
    setError,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<NewUserValues>({ defaultValues: { email: '', fullName: '', role: 'TECHNICIAN', password: '' } })

  const submit = handleSubmit(async (values) => {
    try {
      await createUser.mutateAsync(values)
      reset()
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
      <div className="form__row">
        <label className="field">
          <span>Imię i nazwisko</span>
          <input {...register('fullName', { required: 'Podaj imię i nazwisko' })} />
          {errors.fullName && <small className="field__error">{errors.fullName.message}</small>}
        </label>
        <label className="field">
          <span>E-mail</span>
          <input type="email" {...register('email', { required: 'Podaj e-mail' })} />
          {errors.email && <small className="field__error">{errors.email.message}</small>}
        </label>
      </div>
      <div className="form__row">
        <label className="field">
          <span>Rola</span>
          <select {...register('role')}>
            {Object.entries(roleLabels).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </label>
        <label className="field">
          <span>Hasło początkowe</span>
          <input
            type="password"
            autoComplete="new-password"
            {...register('password', {
              required: 'Podaj hasło',
              minLength: { value: 12, message: 'Co najmniej 12 znaków' },
              maxLength: { value: 72, message: 'Maksymalnie 72 znaki' },
            })}
          />
          {errors.password && <small className="field__error">{errors.password.message}</small>}
        </label>
      </div>
      <div className="form__actions">
        <button type="submit" className="button button--primary" disabled={isSubmitting}>
          Dodaj użytkownika
        </button>
      </div>
    </form>
  )
}
