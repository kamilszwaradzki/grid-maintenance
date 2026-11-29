package pl.gridmaintenance.incident;

import pl.gridmaintenance.user.Role;
import pl.gridmaintenance.user.User;

import static pl.gridmaintenance.incident.IncidentStatus.CLOSED;
import static pl.gridmaintenance.incident.IncidentStatus.IN_PROGRESS;
import static pl.gridmaintenance.incident.IncidentStatus.OPEN;
import static pl.gridmaintenance.incident.IncidentStatus.RESOLVED;

/** The transitions of the incident state machine. Anything not listed here is not a legal move. */
public enum IncidentAction {

    START(OPEN, IN_PROGRESS, false),
    RESOLVE(IN_PROGRESS, RESOLVED, true),
    REOPEN(RESOLVED, IN_PROGRESS, true),
    CLOSE(RESOLVED, CLOSED, false),
    REJECT(OPEN, CLOSED, true);

    private final IncidentStatus from;
    private final IncidentStatus to;
    private final boolean commentRequired;

    IncidentAction(IncidentStatus from, IncidentStatus to, boolean commentRequired) {
        this.from = from;
        this.to = to;
        this.commentRequired = commentRequired;
    }

    boolean permits(User actor, Incident incident) {
        return switch (this) {
            case START -> actor.getRole() == Role.TECHNICIAN
                    && (incident.getAssignee() == null || actor.is(incident.getAssignee()));
            case RESOLVE -> actor.is(incident.getAssignee());
            case REOPEN, CLOSE, REJECT -> actor.getRole().isManagerOrAdmin();
        };
    }

    public IncidentStatus from() {
        return from;
    }

    public IncidentStatus to() {
        return to;
    }

    public boolean commentRequired() {
        return commentRequired;
    }
}
