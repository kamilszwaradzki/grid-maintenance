import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, withQuery, type Page } from '../../api/client'

export type SiteType = 'MAIN_SUBSTATION' | 'SUBSTATION' | 'SWITCHING_STATION'

export interface Site {
  id: string
  code: string
  name: string
  type: SiteType
  voltageKv: number
  address: string | null
  createdAt: string
  updatedAt: string
  version: number
}

export interface SiteInput {
  code: string
  name: string
  type: SiteType
  voltageKv: number
  address: string | null
}

export interface SiteSearch {
  q?: string
  page?: number
  size?: number
}

export const siteKeys = {
  all: ['sites'] as const,
  list: (search: SiteSearch) => [...siteKeys.all, 'list', search] as const,
  detail: (id: string) => [...siteKeys.all, 'detail', id] as const,
}

export function useSites(search: SiteSearch) {
  return useQuery({
    queryKey: siteKeys.list(search),
    queryFn: ({ signal }) => api.get<Page<Site>>(withQuery('/api/sites', { ...search }), signal),
    placeholderData: keepPreviousData,
  })
}

export function useSite(id: string) {
  return useQuery({
    queryKey: siteKeys.detail(id),
    queryFn: ({ signal }) => api.get<Site>(`/api/sites/${id}`, signal),
  })
}

export function useCreateSite() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: SiteInput) => api.post<Site>('/api/sites', input),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: siteKeys.all }),
  })
}

export function useUpdateSite(id: string) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: SiteInput & { version: number }) => api.put<Site>(`/api/sites/${id}`, input),
    onSuccess: (site) => {
      queryClient.setQueryData(siteKeys.detail(id), site)
      return queryClient.invalidateQueries({ queryKey: siteKeys.all })
    },
  })
}

export function useDeleteSite() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => api.delete(`/api/sites/${id}`),
    onSuccess: (_, id) => {
      queryClient.removeQueries({ queryKey: siteKeys.detail(id) })
      return queryClient.invalidateQueries({ queryKey: siteKeys.all })
    },
  })
}
