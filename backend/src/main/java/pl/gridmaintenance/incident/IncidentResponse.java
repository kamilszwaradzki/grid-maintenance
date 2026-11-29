package pl.gridmaintenance.incident;

import pl.gridmaintenance.asset.Asset;
import pl.gridmaintenance.site.Site;
import pl.gridmaintenance.user.User;
import pl.gridmaintenance.user.UserRef;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** {@code availableActions}, {@code canEdit} and {@code canAssign} are computed for the user who asks. */
public record IncidentResponse(
        UUID id,
        AssetRef asset,
        SiteRef site,
        String title,
        String description,
        IncidentSeverity severity,
        IncidentStatus status,
        UserRef reportedBy,
        UserRef assignee,
        List<ActionOption> availableActions,
        boolean canEdit,
        boolean canAssign,
        Instant occurredAt,
        Instant resolvedAt,
        Instant createdAt,
        Instant updatedAt,
        long version) {

    public record AssetRef(UUID id, String serialNumber, String name) {

        static AssetRef from(Asset asset) {
            return new AssetRef(asset.getId(), asset.getSerialNumber(), asset.getName());
        }
    }

    public record SiteRef(UUID id, String code, String name) {

        static SiteRef from(Site site) {
            return new SiteRef(site.getId(), site.getCode(), site.getName());
        }
    }

    public record ActionOption(IncidentAction action, IncidentStatus targetStatus, boolean commentRequired) {

        static ActionOption from(IncidentAction action) {
            return new ActionOption(action, action.to(), action.commentRequired());
        }
    }

    static IncidentResponse from(Incident incident, User viewer) {
        return new IncidentResponse(
                incident.getId(),
                AssetRef.from(incident.getAsset()),
                SiteRef.from(incident.getAsset().getSite()),
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity(),
                incident.getStatus(),
                UserRef.from(incident.getReportedBy()),
                UserRef.from(incident.getAssignee()),
                incident.availableActions(viewer).stream().map(ActionOption::from).toList(),
                incident.canEdit(viewer),
                incident.canAssign(viewer),
                incident.getOccurredAt(),
                incident.getResolvedAt(),
                incident.getCreatedAt(),
                incident.getUpdatedAt(),
                incident.getVersion());
    }
}
