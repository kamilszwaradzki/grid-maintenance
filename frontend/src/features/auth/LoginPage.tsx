import { useForm } from 'react-hook-form'
import { Navigate, useSearchParams } from 'react-router'
import { errorMessage } from '../../api/errors'
import { useSystemInfo } from '../system/useSystemInfo'
import { useCurrentUser, useLogin } from './api'

interface LoginValues {
  email: string
  password: string
}

const DEMO_ACCOUNTS = [
  { email: 'kierownik@demo.local', label: 'Kierownik' },
  { email: 'technik@demo.local', label: 'Technik' },
  { email: 'admin@demo.local', label: 'Administrator' },
]
const DEMO_PASSWORD = 'demo-password-2026'

// only same-app paths, so a crafted link cannot send the user to another site after login
function safeReturnTo(value: string | null): string {
  return value && value.startsWith('/') && !value.startsWith('//') ? value : '/'
}

export function LoginPage() {
  const [searchParams] = useSearchParams()
  const returnTo = safeReturnTo(searchParams.get('returnTo'))
  const { data: user } = useCurrentUser()
  const systemInfo = useSystemInfo()
  const login = useLogin()
  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<LoginValues>({ defaultValues: { email: '', password: '' } })

  if (user) return <Navigate to={returnTo} replace />

  const submit = handleSubmit(async (values) => {
    try {
      await login.mutateAsync(values)
    } catch {
      // shown from login.error below
    }
  })

  return (
    <div className="login">
      <h1>Grid Maintenance</h1>
      <p className="muted">Zgłoszenia awarii i przeglądy infrastruktury sieciowej</p>

      <form className="form card" onSubmit={submit} noValidate>
        <h2>Logowanie</h2>
        {login.isError && (
          <p className="error-box" role="alert">
            {errorMessage(login.error)}
          </p>
        )}
        <label className="field">
          <span>E-mail</span>
          <input type="email" autoComplete="username" {...register('email', { required: 'Podaj e-mail' })} />
          {errors.email && <small className="field__error">{errors.email.message}</small>}
        </label>
        <label className="field">
          <span>Hasło</span>
          <input
            type="password"
            autoComplete="current-password"
            {...register('password', { required: 'Podaj hasło' })}
          />
          {errors.password && <small className="field__error">{errors.password.message}</small>}
        </label>
        <button type="submit" className="button button--primary" disabled={isSubmitting}>
          {isSubmitting ? 'Logowanie…' : 'Zaloguj'}
        </button>
      </form>

      {systemInfo.data?.demo && (
        <section className="card demo-accounts">
          <h2>Konta demo</h2>
          <p className="muted">
            Hasło dla wszystkich: <code>{DEMO_PASSWORD}</code>
          </p>
          <div className="page-header__actions">
            {DEMO_ACCOUNTS.map((account) => (
              <button
                key={account.email}
                type="button"
                className="button"
                onClick={() => {
                  setValue('email', account.email)
                  setValue('password', DEMO_PASSWORD)
                }}
              >
                {account.label}
              </button>
            ))}
          </div>
        </section>
      )}
    </div>
  )
}
