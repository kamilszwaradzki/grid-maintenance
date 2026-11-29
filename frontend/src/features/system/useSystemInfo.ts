import { useQuery } from '@tanstack/react-query'
import { api } from '../../api/client'

export interface SystemInfo {
  name: string
  version: string
  schemaVersion: string
  demo: boolean
}

export function useSystemInfo() {
  return useQuery({
    queryKey: ['system', 'info'],
    queryFn: ({ signal }) => api.get<SystemInfo>('/api/system/info', signal),
  })
}
