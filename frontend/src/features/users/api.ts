import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, withQuery } from '../../api/client'
import type { Role, User } from '../auth/api'

export const userKeys = {
  all: ['users'] as const,
  list: (role?: Role) => [...userKeys.all, 'list', role ?? 'all'] as const,
}

export function useUsers(role?: Role, options: { enabled?: boolean } = {}) {
  return useQuery({
    ...options,
    queryKey: userKeys.list(role),
    queryFn: ({ signal }) => api.get<User[]>(withQuery('/api/users', { role }), signal),
  })
}

export function useCreateUser() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: { email: string; fullName: string; role: Role; password: string }) =>
      api.post<User>('/api/users', input),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: userKeys.all }),
  })
}

export function useUpdateUser() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, ...input }: { id: string; fullName: string; role: Role; enabled: boolean; version: number }) =>
      api.put<User>(`/api/users/${id}`, input),
    onSettled: () => queryClient.invalidateQueries({ queryKey: userKeys.all }),
  })
}
