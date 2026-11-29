import type { AssetStatus, AssetType } from './api'

export const assetTypeLabels: Record<AssetType, string> = {
  TRANSFORMER: 'Transformator',
  CIRCUIT_BREAKER: 'Wyłącznik',
  DISCONNECTOR: 'Odłącznik',
  PROTECTION_RELAY: 'Przekaźnik zabezpieczeniowy',
  METER: 'Licznik',
}

export const assetStatusLabels: Record<AssetStatus, string> = {
  IN_SERVICE: 'W eksploatacji',
  OUT_OF_SERVICE: 'Wyłączone z ruchu',
  DECOMMISSIONED: 'Zlikwidowane',
}
