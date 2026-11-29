import type { IncidentSeverity, IncidentStatus } from './api'

export const severityLabels: Record<IncidentSeverity, string> = {
  LOW: 'Niska',
  MEDIUM: 'Średnia',
  HIGH: 'Wysoka',
  CRITICAL: 'Krytyczna',
}

export const incidentStatusLabels: Record<IncidentStatus, string> = {
  OPEN: 'Nowe',
  IN_PROGRESS: 'W realizacji',
  RESOLVED: 'Rozwiązane',
  CLOSED: 'Zamknięte',
}

export function transitionLabel(from: IncidentStatus, to: IncidentStatus): string {
  switch (to) {
    case 'IN_PROGRESS':
      return from === 'RESOLVED' ? 'Otwórz ponownie' : 'Rozpocznij prace'
    case 'RESOLVED':
      return 'Oznacz jako rozwiązane'
    case 'CLOSED':
      return from === 'OPEN' ? 'Zamknij bez działań' : 'Zamknij'
    case 'OPEN':
      return incidentStatusLabels.OPEN
  }
}
