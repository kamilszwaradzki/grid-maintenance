import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, withQuery, type Page } from '../../api/client'

export type IncidentSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
export type IncidentStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED'
export type IncidentAction = 'START' | 'RESOLVE' | 'REOPEN' | 'CLOSE' | 'REJECT'
export type HistoryEntryType = 'REPORTED' | 'UPDATED' | 'ASSIGNED' | IncidentAction

interface UserRef {
  id: string
  fullName: string
}

export interface ActionOption {
  action: IncidentAction
  targetStatus: IncidentStatus
  commentRequired: boolean
}

export interface HistoryEntry {
  id: string
  action: HistoryEntryType
  fromStatus: IncidentStatus | null
  toStatus: IncidentStatus
  actor: UserRef | null
  assignee: UserRef | null
  comment: string | null
  occurredAt: string
}

export interface Incident {
  id: string
  asset: { id: string; serialNumber: string; name: string }
  site: { id: string; code: string; name: string }
  title: string
  description: string | null
  severity: IncidentSeverity
  status: IncidentStatus
  reportedBy: UserRef | null
  assignee: UserRef | null
  availableActions: ActionOption[]
  canEdit: boolean
  canAssign: boolean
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
  assigneeId?: string
  status?: string
  severity?: string
  page?: number
  size?: number
}

export const incidentKeys = {
  all: ['incidents'] as const,
  list: (search: IncidentSearch) => [...incidentKeys.all, 'list', search] as const,
  detail: (id: string) => [...incidentKeys.all, 'detail', id] as const,
  history: (id: string) => [...incidentKeys.all, 'history', id] as const,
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

export function useIncidentHistory(id: string) {
  return useQuery({
    queryKey: incidentKeys.history(id),
    queryFn: ({ signal }) => api.get<HistoryEntry[]>(`/api/incidents/${id}/history`, signal),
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

function useIncidentMutation<T>(id: string, mutationFn: (input: T) => Promise<Incident>) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn,
    onSuccess: (incident) => {
      queryClient.setQueryData(incidentKeys.detail(id), incident)
      return queryClient.invalidateQueries({ queryKey: incidentKeys.all })
    },
    // a 409 usually means someone else changed the incident; show its current state
    onError: () => queryClient.invalidateQueries({ queryKey: incidentKeys.detail(id) }),
  })
}

export function usePerformIncidentAction(id: string) {
  return useIncidentMutation(id, (input: { action: IncidentAction; comment: string | null; version: number }) =>
    api.post<Incident>(`/api/incidents/${id}/actions`, input),
  )
}

export function useAssignIncident(id: string) {
  return useIncidentMutation(id, (input: { assigneeId: string; version: number }) =>
    api.put<Incident>(`/api/incidents/${id}/assignee`, input),
  )
}
