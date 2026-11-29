import { useContext } from 'react'
import { UserContext } from './userContext'

/** The logged-in user; available in every page rendered inside RequireAuth. */
export function useUser() {
  const user = useContext(UserContext)
  if (!user) throw new Error('useUser() used outside RequireAuth')
  return user
}
