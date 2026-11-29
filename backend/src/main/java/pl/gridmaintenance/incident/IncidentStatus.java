package pl.gridmaintenance.incident;

import java.util.Set;

public enum IncidentStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    public Set<IncidentStatus> allowedNext() {
        return switch (this) {
            case OPEN -> Set.of(IN_PROGRESS, CLOSED);
            case IN_PROGRESS -> Set.of(RESOLVED);
            case RESOLVED -> Set.of(IN_PROGRESS, CLOSED);
            case CLOSED -> Set.of();
        };
    }

    public boolean canChangeTo(IncidentStatus next) {
        return allowedNext().contains(next);
    }
}
