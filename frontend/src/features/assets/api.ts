import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, withQuery, type Page } from '../../api/client'

export type AssetType = 'TRANSFORMER' | 'CIRCUIT_BREAKER' | 'DISCONNECTOR' | 'PROTECTION_RELAY' | 'METER'
export type AssetStatus = 'IN_SERVICE' | 'OUT_OF_SERVICE' | 'DECOMMISSIONED'

export interface Asset {
  id: string
  site: { id: string; code: string; name: string }
  serialNumber: string
  name: string
  type: AssetType
  status: AssetStatus
  manufacturer: string | null
  installedOn: string | null
  createdAt: string
  updatedAt: string
  version: number
}

export interface AssetInput {
  siteId: string
  serialNumber: string
  name: string
  type: AssetType
  status: AssetStatus
  manufacturer: string | null
  installedOn: string | null
}

export interface AssetSearch {
  siteId?: string
  q?: string
  status?: string
  page?: number
  size?: number
}

export const assetKeys = {
  all: ['assets'] as const,
  list: (search: AssetSearch) => [...assetKeys.all, 'list', search] as const,
  detail: (id: string) => [...assetKeys.all, 'detail', id] as const,
}

export function useAssets(search: AssetSearch, options: { enabled?: boolean } = {}) {
  return useQuery({
    ...options,
    queryKey: assetKeys.list(search),
    queryFn: ({ signal }) => api.get<Page<Asset>>(withQuery('/api/assets', { ...search }), signal),
    placeholderData: keepPreviousData,
  })
}

export function useAsset(id: string) {
  return useQuery({
    queryKey: assetKeys.detail(id),
    queryFn: ({ signal }) => api.get<Asset>(`/api/assets/${id}`, signal),
  })
}

export function useCreateAsset() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: AssetInput) => api.post<Asset>('/api/assets', input),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: assetKeys.all }),
  })
}

export function useUpdateAsset(id: string) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: AssetInput & { version: number }) => api.put<Asset>(`/api/assets/${id}`, input),
    onSuccess: (asset) => {
      queryClient.setQueryData(assetKeys.detail(id), asset)
      return queryClient.invalidateQueries({ queryKey: assetKeys.all })
    },
  })
}

export function useDeleteAsset() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id: string) => api.delete(`/api/assets/${id}`),
    onSuccess: (_, id) => {
      queryClient.removeQueries({ queryKey: assetKeys.detail(id) })
      return queryClient.invalidateQueries({ queryKey: assetKeys.all })
    },
  })
}
