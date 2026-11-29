package pl.gridmaintenance.incident;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import pl.gridmaintenance.user.User;

import java.time.Instant;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "incident_history")
public class IncidentHistoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private HistoryEntryType action;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 16)
    private IncidentStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 16)
    private IncidentStatus toStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @Column(length = 2000)
    private String comment;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected IncidentHistoryEntry() {
    }

    IncidentHistoryEntry(Incident incident, HistoryEntryType action, IncidentStatus fromStatus, IncidentStatus toStatus,
                         User actor, User assignee, String comment, Instant occurredAt) {
        this.incident = incident;
        this.action = action;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.actor = actor;
        this.assignee = assignee;
        this.comment = comment;
        this.occurredAt = occurredAt;
    }

    public UUID getId() {
        return id;
    }

    public HistoryEntryType getAction() {
        return action;
    }

    public IncidentStatus getFromStatus() {
        return fromStatus;
    }

    public IncidentStatus getToStatus() {
        return toStatus;
    }

    public User getActor() {
        return actor;
    }

    public User getAssignee() {
        return assignee;
    }

    public String getComment() {
        return comment;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
