import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, ApiError } from '../../api/client'

export type Role = 'TECHNICIAN' | 'MANAGER' | 'ADMIN'

export interface User {
  id: string
  email: string
  fullName: string
  role: Role
  enabled: boolean
  version: number
}

export const meKey = ['auth', 'me'] as const

async function fetchMe(signal: AbortSignal): Promise<User | null> {
  try {
    return await api.get<User>('/api/auth/me', signal)
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null
    throw error
  }
}

export function useCurrentUser() {
  return useQuery({
    queryKey: meKey,
    queryFn: ({ signal }) => fetchMe(signal),
    staleTime: Infinity,
  })
}

export function useLogin() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (credentials: { email: string; password: string }) =>
      api.post<{ user: User; expiresAt: string }>('/api/auth/login', credentials),
    onSuccess: ({ user }) => {
      // data cached for a previous user must not leak into this session
      queryClient.removeQueries({ predicate: (query) => query.queryKey[0] !== 'auth' })
      queryClient.setQueryData(meKey, user)
    },
  })
}

export function useLogout() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: () => api.post<void>('/api/auth/logout', {}),
    onSettled: () => {
      queryClient.clear()
      queryClient.setQueryData(meKey, null)
    },
  })
}

export function useChangePassword() {
  return useMutation({
    mutationFn: (input: { currentPassword: string; newPassword: string }) =>
      api.post<void>('/api/auth/password', input),
  })
}
