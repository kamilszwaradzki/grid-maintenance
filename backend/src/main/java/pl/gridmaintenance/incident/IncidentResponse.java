package pl.gridmaintenance.incident;

import pl.gridmaintenance.asset.Asset;
import pl.gridmaintenance.site.Site;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record IncidentResponse(
        UUID id,
        AssetRef asset,
        SiteRef site,
        String title,
        String description,
        IncidentSeverity severity,
        IncidentStatus status,
        List<IncidentStatus> allowedTransitions,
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

    static IncidentResponse from(Incident incident) {
        return new IncidentResponse(
                incident.getId(),
                AssetRef.from(incident.getAsset()),
                SiteRef.from(incident.getAsset().getSite()),
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getStatus().allowedNext().stream().sorted().toList(),
                incident.getOccurredAt(),
                incident.getResolvedAt(),
                incident.getCreatedAt(),
                incident.getUpdatedAt(),
                incident.getVersion());
    }
}
