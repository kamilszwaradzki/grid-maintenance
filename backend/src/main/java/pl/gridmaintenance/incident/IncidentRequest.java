package pl.gridmaintenance.incident;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import pl.gridmaintenance.common.validation.OnUpdate;

import java.time.Instant;
import java.util.UUID;

public record IncidentRequest(
        @NotNull
        UUID assetId,

        @NotBlank @Size(max = 200)
        String title,

        @Size(max = 4000)
        String description,

        @NotNull
        IncidentSeverity severity,

        @NotNull @PastOrPresent
        Instant occurredAt,

        @NotNull(groups = OnUpdate.class)
        Long version) {
}
