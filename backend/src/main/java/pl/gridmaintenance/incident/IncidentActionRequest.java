package pl.gridmaintenance.incident;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IncidentActionRequest(
        @NotNull
        IncidentAction action,

        @Size(max = 2000)
        String comment,

        @NotNull
        Long version) {
}
