import type { SiteType } from './api'

export const siteTypeLabels: Record<SiteType, string> = {
  MAIN_SUBSTATION: 'GPZ (WN/SN)',
  SUBSTATION: 'Stacja transformatorowa SN/nn',
  SWITCHING_STATION: 'Rozdzielnia sieciowa',
}
