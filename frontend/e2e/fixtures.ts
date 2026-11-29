import type { APIRequestContext } from '@playwright/test'

export const DEMO_PASSWORD = 'demo-password-2026'

export const demoUsers = {
  admin: 'admin@demo.local',
  manager: 'kierownik@demo.local',
  technician: 'technik@demo.local',
} as const

export const storageStateOf = (role: keyof typeof demoUsers) => `e2e/.auth/${role}.json`

export const unique = () => `${Date.now()}${Math.floor(Math.random() * 1000)}`

export async function createSite(request: APIRequestContext) {
  const response = await request.post('/api/sites', {
    data: { code: `E2E-${unique()}`, name: 'GPZ Testowy', type: 'MAIN_SUBSTATION', voltageKv: 110, address: null },
  })
  return (await response.json()) as { id: string; code: string }
}

export async function createAsset(request: APIRequestContext, siteId: string, serialNumber = `SN-${unique()}`) {
  const response = await request.post('/api/assets', {
    data: {
      siteId,
      serialNumber,
      name: 'Transformator T1',
      type: 'TRANSFORMER',
      status: 'IN_SERVICE',
      manufacturer: null,
      installedOn: null,
    },
  })
  return (await response.json()) as { id: string; serialNumber: string }
}

export async function createIncident(request: APIRequestContext, assetId: string, title: string) {
  const response = await request.post('/api/incidents', {
    data: { assetId, title, description: null, severity: 'MEDIUM', occurredAt: new Date().toISOString() },
  })
  return (await response.json()) as { id: string; version: number }
}
