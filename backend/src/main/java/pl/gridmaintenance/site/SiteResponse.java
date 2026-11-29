package pl.gridmaintenance.site;

import java.time.Instant;
import java.util.UUID;

public record SiteResponse(
        UUID id,
        String code,
        String name,
        SiteType type,
        int voltageKv,
        String address,
        Instant createdAt,
        Instant updatedAt,
        long version) {

    static SiteResponse from(Site site) {
        return new SiteResponse(
                site.getId(),
                site.getCode(),
                site.getName(),
                site.getType(),
                site.getVoltageKv(),
                site.getAddress(),
                site.getCreatedAt(),
                site.getUpdatedAt(),
                site.getVersion());
    }
}
