package pl.gridmaintenance.asset;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import pl.gridmaintenance.common.validation.OnUpdate;

import java.time.LocalDate;
import java.util.UUID;

public record AssetRequest(
        @NotNull
        UUID siteId,

        @NotBlank @Size(max = 64)
        String serialNumber,

        @NotBlank @Size(max = 200)
        String name,

        @NotNull
        AssetType type,

        @NotNull
        AssetStatus status,

        @Size(max = 100)
        String manufacturer,

        @PastOrPresent
        LocalDate installedOn,

        @NotNull(groups = OnUpdate.class)
        Long version) {
}
