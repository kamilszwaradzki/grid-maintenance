import { useQuery } from '@tanstack/react-query'
import { apiGet } from '../../api/client'

export interface SystemInfo {
  name: string
  version: string
  schemaVersion: string
}

export function useSystemInfo() {
  return useQuery({
    queryKey: ['system', 'info'],
    queryFn: ({ signal }) => apiGet<SystemInfo>('/api/system/info', { signal }),
  })
}
