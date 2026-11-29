package pl.gridmaintenance.incident;

import pl.gridmaintenance.user.UserRef;

import java.time.Instant;
import java.util.UUID;

public record HistoryEntryResponse(
        UUID id,
        HistoryEntryType action,
        IncidentStatus fromStatus,
        IncidentStatus toStatus,
        UserRef actor,
        UserRef assignee,
        String comment,
        Instant occurredAt) {

    static HistoryEntryResponse from(IncidentHistoryEntry entry) {
        return new HistoryEntryResponse(
                entry.getId(),
                entry.getAction(),
                entry.getFromStatus(),
                entry.getToStatus(),
                UserRef.from(entry.getActor()),
                UserRef.from(entry.getAssignee()),
                entry.getComment(),
                entry.getOccurredAt());
    }
}
