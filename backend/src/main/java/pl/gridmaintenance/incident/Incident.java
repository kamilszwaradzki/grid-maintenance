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
import jakarta.persistence.Version;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import pl.gridmaintenance.asset.Asset;
import pl.gridmaintenance.common.error.ConflictException;

import java.time.Instant;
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

    public Incident(Asset asset, String title, String description, IncidentSeverity severity, Instant occurredAt) {
        this.asset = asset;
        this.status = IncidentStatus.OPEN;
        setDetails(title, description, severity, occurredAt);
    }

    public void updateDetails(String title, String description, IncidentSeverity severity, Instant occurredAt) {
        if (status == IncidentStatus.CLOSED) {
            throw new ConflictException("A closed incident cannot be edited.");
        }
        setDetails(title, description, severity, occurredAt);
    }

    public void changeStatus(IncidentStatus next, Instant now) {
        if (!status.canChangeTo(next)) {
            throw new ConflictException("Cannot change incident status from %s to %s.".formatted(status, next));
        }
        if (next == IncidentStatus.RESOLVED) {
            resolvedAt = now;
        } else if (next == IncidentStatus.IN_PROGRESS) {
            resolvedAt = null;
        }
        status = next;
    }

    private void setDetails(String title, String description, IncidentSeverity severity, Instant occurredAt) {
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.occurredAt = occurredAt;
    }

    public UUID getId() {
        return id;
    }

    public Asset getAsset() {
        return asset;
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
