package pl.gridmaintenance.incident;

public enum HistoryEntryType {
    REPORTED,
    UPDATED,
    ASSIGNED,
    START,
    RESOLVE,
    REOPEN,
    CLOSE,
    REJECT;

    static HistoryEntryType of(IncidentAction action) {
        return valueOf(action.name());
    }
}
