import type { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router'
import { ErrorBox, Loading } from '../../components/QueryState'
import { useCurrentUser } from './api'
import { UserContext } from './userContext'

export function RequireAuth({ children }: { children: ReactNode }) {
  const { data: user, isPending, isError, error } = useCurrentUser()
  const location = useLocation()

  if (isPending) return <Loading />
  if (isError) return <ErrorBox error={error} />
  if (!user) {
    const returnTo = encodeURIComponent(location.pathname + location.search)
    return <Navigate to={`/login?returnTo=${returnTo}`} replace />
  }
  // through context rather than a second query subscription, so pages never render without a user
  return <UserContext.Provider value={user}>{children}</UserContext.Provider>
}
