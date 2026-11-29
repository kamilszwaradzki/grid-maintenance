import type { HistoryEntryType, IncidentAction, IncidentSeverity, IncidentStatus } from './api'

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

export const actionLabels: Record<IncidentAction, string> = {
  START: 'Rozpocznij prace',
  RESOLVE: 'Oznacz jako rozwiązane',
  REOPEN: 'Otwórz ponownie',
  CLOSE: 'Zamknij',
  REJECT: 'Odrzuć',
}

export const historyLabels: Record<HistoryEntryType, string> = {
  REPORTED: 'zgłosił(a) awarię',
  UPDATED: 'zmienił(a) szczegóły',
  ASSIGNED: 'przydzielił(a) zgłoszenie',
  START: 'rozpoczął(-ęła) prace',
  RESOLVE: 'oznaczył(a) jako rozwiązane',
  REOPEN: 'otworzył(a) ponownie',
  CLOSE: 'zamknął(-ęła) zgłoszenie',
  REJECT: 'odrzucił(a) zgłoszenie',
}
