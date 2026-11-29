import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, withQuery, type Page } from '../../api/client'

export type IncidentSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
export type IncidentStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED'

export interface Incident {
  id: string
  asset: { id: string; serialNumber: string; name: string }
  site: { id: string; code: string; name: string }
  title: string
  description: string | null
  severity: IncidentSeverity
  status: IncidentStatus
  allowedTransitions: IncidentStatus[]
  occurredAt: string
  resolvedAt: string | null
  createdAt: string
  updatedAt: string
  version: number
}

export interface IncidentInput {
  assetId: string
  title: string
  description: string | null
  severity: IncidentSeverity
  occurredAt: string
}

export interface IncidentSearch {
  siteId?: string
  assetId?: string
  status?: string
  severity?: string
  page?: number
  size?: number
}

export const incidentKeys = {
  all: ['incidents'] as const,
  list: (search: IncidentSearch) => [...incidentKeys.all, 'list', search] as const,
  detail: (id: string) => [...incidentKeys.all, 'detail', id] as const,
}

export function useIncidents(search: IncidentSearch) {
  return useQuery({
    queryKey: incidentKeys.list(search),
    queryFn: ({ signal }) => api.get<Page<Incident>>(withQuery('/api/incidents', { ...search }), signal),
    placeholderData: keepPreviousData,
  })
}

export function useIncident(id: string) {
  return useQuery({
    queryKey: incidentKeys.detail(id),
    queryFn: ({ signal }) => api.get<Incident>(`/api/incidents/${id}`, signal),
  })
}

export function useCreateIncident() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: IncidentInput) => api.post<Incident>('/api/incidents', input),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: incidentKeys.all }),
  })
}

export function useUpdateIncident(id: string) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (input: IncidentInput & { version: number }) => api.put<Incident>(`/api/incidents/${id}`, input),
    onSuccess: (incident) => {
      queryClient.setQueryData(incidentKeys.detail(id), incident)
      return queryClient.invalidateQueries({ queryKey: incidentKeys.all })
    },
  })
}

export function useChangeIncidentStatus(id: string) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (change: { status: IncidentStatus; version: number }) =>
      api.patch<Incident>(`/api/incidents/${id}/status`, change),
    onSuccess: (incident) => {
      queryClient.setQueryData(incidentKeys.detail(id), incident)
      return queryClient.invalidateQueries({ queryKey: incidentKeys.all })
    },
    // a 409 usually means someone else moved the incident; show the current state
    onError: () => queryClient.invalidateQueries({ queryKey: incidentKeys.detail(id) }),
  })
}
