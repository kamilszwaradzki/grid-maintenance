package pl.gridmaintenance.incident;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignIncidentRequest(@NotNull UUID assigneeId, @NotNull Long version) {
}
