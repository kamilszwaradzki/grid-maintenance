package pl.gridmaintenance.asset;

import pl.gridmaintenance.site.Site;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AssetResponse(
        UUID id,
        SiteRef site,
        String serialNumber,
        String name,
        AssetType type,
        AssetStatus status,
        String manufacturer,
        LocalDate installedOn,
        Instant createdAt,
        Instant updatedAt,
        long version) {

    public record SiteRef(UUID id, String code, String name) {

        static SiteRef from(Site site) {
            return new SiteRef(site.getId(), site.getCode(), site.getName());
        }
    }

    static AssetResponse from(Asset asset) {
        return new AssetResponse(
                asset.getId(),
                SiteRef.from(asset.getSite()),
                asset.getSerialNumber(),
                asset.getName(),
                asset.getType(),
                asset.getStatus(),
                asset.getManufacturer(),
                asset.getInstalledOn(),
                asset.getCreatedAt(),
                asset.getUpdatedAt(),
                asset.getVersion());
    }
}
