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
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import pl.gridmaintenance.asset.Asset;
import pl.gridmaintenance.common.error.ConflictException;
import pl.gridmaintenance.common.error.ForbiddenException;
import pl.gridmaintenance.common.error.InvalidRequestException;
import pl.gridmaintenance.user.Role;
import pl.gridmaintenance.user.User;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "incident")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false, updatable = false)
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by_id", updatable = false)
    private User reportedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private IncidentStatus status;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    // Every change records a history entry here; IncidentService persists them in the same transaction.
    @Transient
    private final List<IncidentHistoryEntry> pendingHistory = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private long version;

    protected Incident() {
    }

    public Incident(Asset asset, User reportedBy, String title, String description, IncidentSeverity severity,
                    Instant occurredAt, Instant now) {
        this.asset = asset;
        this.reportedBy = reportedBy;
        this.status = IncidentStatus.OPEN;
        setDetails(title, description, severity, occurredAt);
        record(HistoryEntryType.REPORTED, null, reportedBy, null, null, now);
    }

    public void updateDetails(User actor, String title, String description, IncidentSeverity severity,
                              Instant occurredAt, Instant now) {
        if (status == IncidentStatus.CLOSED) {
            throw new ConflictException("A closed incident cannot be edited.");
        }
        if (!canEdit(actor)) {
            throw new ForbiddenException("Only a manager, or the reporter while the incident is open, can edit it.");
        }
        setDetails(title, description, severity, occurredAt);
        record(HistoryEntryType.UPDATED, status, actor, null, null, now);
    }

    public void assign(User newAssignee, User actor, Instant now) {
        if (!actor.getRole().isManagerOrAdmin()) {
            throw new ForbiddenException("Only a manager can assign incidents.");
        }
        if (status != IncidentStatus.OPEN && status != IncidentStatus.IN_PROGRESS) {
            throw new ConflictException("Only open or in-progress incidents can be assigned.");
        }
        if (newAssignee.getRole() != Role.TECHNICIAN || !newAssignee.isEnabled()) {
            throw new InvalidRequestException("assigneeId", "The assignee must be an active technician");
        }
        assignee = newAssignee;
        record(HistoryEntryType.ASSIGNED, status, actor, newAssignee, null, now);
    }

    public void perform(IncidentAction action, User actor, String comment, Instant now) {
        if (status != action.from()) {
            throw new ConflictException("Cannot %s an incident that is %s.".formatted(action, status));
        }
        if (!action.permits(actor, this)) {
            throw new ForbiddenException("You are not allowed to %s this incident.".formatted(action));
        }
        if (action.commentRequired() && (comment == null || comment.isBlank())) {
            throw new InvalidRequestException("comment", "A comment is required to %s an incident".formatted(action));
        }
        if (action == IncidentAction.START && assignee == null) {
            assignee = actor;
        }
        IncidentStatus previous = status;
        status = action.to();
        resolvedAt = switch (status) {
            case RESOLVED -> now;
            case IN_PROGRESS -> null;
            default -> resolvedAt;
        };
        record(HistoryEntryType.of(action), previous, actor, assignee, comment, now);
    }

    public List<IncidentAction> availableActions(User actor) {
        return Arrays.stream(IncidentAction.values())
                .filter(action -> action.from() == status && action.permits(actor, this))
                .toList();
    }

    public boolean canEdit(User actor) {
        if (status == IncidentStatus.CLOSED) {
            return false;
        }
        return actor.getRole().isManagerOrAdmin() || (status == IncidentStatus.OPEN && actor.is(reportedBy));
    }

    public boolean canAssign(User actor) {
        return actor.getRole().isManagerOrAdmin()
                && (status == IncidentStatus.OPEN || status == IncidentStatus.IN_PROGRESS);
    }

    private void setDetails(String title, String description, IncidentSeverity severity, Instant occurredAt) {
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.occurredAt = occurredAt;
    }

    private void record(HistoryEntryType type, IncidentStatus from, User actor, User entryAssignee, String comment,
                        Instant now) {
        pendingHistory.add(new IncidentHistoryEntry(this, type, from, status, actor, entryAssignee, comment, now));
    }

    public List<IncidentHistoryEntry> takePendingHistory() {
        List<IncidentHistoryEntry> entries = List.copyOf(pendingHistory);
        pendingHistory.clear();
        return entries;
    }

    public UUID getId() {
        return id;
    }

    public Asset getAsset() {
        return asset;
    }

    public User getReportedBy() {
        return reportedBy;
    }

    public User getAssignee() {
        return assignee;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public IncidentSeverity getSeverity() {
        return severity;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }
}
