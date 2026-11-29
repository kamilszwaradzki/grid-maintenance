package pl.gridmaintenance.incident;

import jakarta.validation.constraints.NotNull;

public record IncidentStatusChange(@NotNull IncidentStatus status, @NotNull Long version) {
}
